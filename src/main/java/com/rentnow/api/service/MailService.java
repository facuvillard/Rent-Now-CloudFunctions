package com.rentnow.api.service;

import com.rentnow.api.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;

/** Correos en texto plano, enviados después del commit y sin bloquear la petición. */
@Service
public class MailService {
    public record Mail(String to, String replyTo, String subject, String body) {}

    private final ApplicationEventPublisher events;

    MailService(ApplicationEventPublisher events) { this.events = events; }

    public void send(String to, String subject, String body) { send(to, null, subject, body); }

    public void send(String to, String replyTo, String subject, String body) {
        if (to != null && !to.isBlank()) events.publishEvent(new Mail(to, replyTo, subject, body));
    }

    @Component
    static class Sender {
        private static final Logger log = LoggerFactory.getLogger(Sender.class);
        private final JavaMailSender mailer;
        private final AppProperties props;

        Sender(JavaMailSender mailer, AppProperties props) {
            this.mailer = mailer;
            this.props = props;
        }

        @Async
        @TransactionalEventListener(fallbackExecution = true)
        public void deliver(Mail mail) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(props.mailFrom());
                message.setTo(mail.to());
                if (mail.replyTo() != null) message.setReplyTo(mail.replyTo());
                message.setSubject(mail.subject().replaceAll("[\\r\\n]+", " "));
                message.setText(mail.body());
                mailer.send(message);
            } catch (Exception e) {
                log.error("No se pudo enviar el correo '{}'", mail.subject(), e);
            }
        }
    }
}
