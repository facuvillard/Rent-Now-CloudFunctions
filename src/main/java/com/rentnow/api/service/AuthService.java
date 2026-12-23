package com.rentnow.api.service;

import com.rentnow.api.config.AppProperties;
import com.rentnow.api.dto.AuthDtos.*;
import com.rentnow.api.error.ApiException;
import com.rentnow.api.model.PasswordResetToken;
import com.rentnow.api.model.User;
import com.rentnow.api.repository.PasswordResetTokenRepository;
import com.rentnow.api.repository.UserRepository;
import com.rentnow.api.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class AuthService {
    private final UserRepository users;
    private final PasswordResetTokenRepository tokens;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final GoogleTokenVerifier google;
    private final MailService mail;
    private final AppProperties props;
    private final Clock clock;

    AuthService(UserRepository users, PasswordResetTokenRepository tokens, PasswordEncoder encoder, JwtService jwt,
                GoogleTokenVerifier google, MailService mail, AppProperties props, Clock clock) {
        this.users = users;
        this.tokens = tokens;
        this.encoder = encoder;
        this.jwt = jwt;
        this.google = google;
        this.mail = mail;
        this.props = props;
        this.clock = clock;
    }

    public static String normalize(String email) { return email.trim().toLowerCase(Locale.ROOT); }

    public Session register(Register r) {
        String email = normalize(r.email());
        if (users.findByEmailIgnoreCase(email).isPresent()) throw ApiException.conflict("El email ya está registrado");
        User u = new User();
        u.email = email;
        u.passwordHash = encoder.encode(r.password());
        u.role = r.role() == null ? "CLIENT" : r.role();
        u.firstName = r.firstName();
        u.lastName = r.lastName();
        u.phone = r.phone();
        u.province = r.province();
        u.city = r.city();
        u.address = r.address();
        u.birthDate = r.birthDate();
        return session(users.save(u));
    }

    public Session login(Login r) {
        User u = users.findByEmailIgnoreCase(normalize(r.email()))
                .filter(x -> x.passwordHash != null && encoder.matches(r.password(), x.passwordHash) && x.enabled)
                .orElseThrow(() -> ApiException.unauthorized("Email o contraseña incorrectos"));
        return session(u);
    }

    public Session google(Google r) {
        var identity = google.verify(r.idToken()).orElseThrow(() -> ApiException.unauthorized("No se pudo validar la cuenta de Google"));
        User u = users.findByEmailIgnoreCase(normalize(identity.email())).orElseGet(() -> {
            User created = new User();
            created.email = normalize(identity.email());
            created.firstName = identity.firstName();
            created.lastName = identity.lastName();
            return users.save(created);
        });
        if (!u.enabled) throw ApiException.unauthorized("La cuenta está deshabilitada");
        return session(u);
    }

    private Session session(User u) { return new Session(jwt.generate(u), UserResponse.of(u)); }

    /** No revela si el email existe. */
    public void forgotPassword(String email) {
        users.findByEmailIgnoreCase(normalize(email)).filter(u -> u.enabled).ifPresent(u -> sendPasswordLink(u, "Restablecé tu contraseña"));
    }

    public void sendPasswordLink(User user, String subject) {
        byte[] random = new byte[32];
        new SecureRandom().nextBytes(random);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
        PasswordResetToken entity = new PasswordResetToken();
        entity.tokenHash = hash(token);
        entity.user = user;
        entity.expiresAt = LocalDateTime.now(clock).plusHours(1);
        tokens.save(entity);
        String base = "CLIENT".equals(user.role) ? props.clientUrl() : props.adminUrl();
        mail.send(user.email, subject, "Entrá a este enlace para definir tu contraseña (vence en una hora):\n\n"
                + base + "/reset-password?token=" + token);
    }

    public void resetPassword(Reset r) {
        String hash = hash(r.token());
        if (tokens.consume(hash, LocalDateTime.now(clock)) != 1) throw ApiException.badRequest("El enlace no es válido o venció");
        tokens.findById(hash).orElseThrow().user.passwordHash = encoder.encode(r.password());
    }

    private static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
