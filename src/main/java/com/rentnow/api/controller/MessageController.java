package com.rentnow.api.controller;

import com.rentnow.api.dto.*;
import com.rentnow.api.model.BookingStatus;
import com.rentnow.api.security.AuthUser;
import com.rentnow.api.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
class MessageController {
    private final MailService mail;
    private final RateLimiter limiter;
    private final UserService users;
    private final com.rentnow.api.config.AppProperties props;

    MessageController(MailService mail, RateLimiter limiter, UserService users, com.rentnow.api.config.AppProperties props) {
        this.mail = mail;
        this.limiter = limiter;
        this.users = users;
        this.props = props;
    }

    @PostMapping("/contact") @ResponseStatus(HttpStatus.ACCEPTED)
    void contact(@Valid @RequestBody OtherDtos.Contact body, HttpServletRequest request) {
        limiter.check("contact:" + request.getRemoteAddr());
        mail.send(props.contactTo(), body.email(), "Contacto: " + body.subject(), "De: " + body.name() + " <" + body.email()
                + ">\nTeléfono: " + Objects.toString(body.phone(), "-") + "\n\n" + body.message());
    }

    @PostMapping("/help") @ResponseStatus(HttpStatus.ACCEPTED)
    void help(@Valid @RequestBody OtherDtos.Help body, @AuthenticationPrincipal AuthUser user) {
        limiter.check("help:" + user.id());
        String email = users.get(user.id()).email();
        mail.send(props.contactTo(), email, "Ayuda: " + body.subject(), "De: " + email + "\n\n" + body.message());
    }
}
