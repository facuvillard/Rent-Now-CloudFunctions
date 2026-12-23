package com.rentnow.api.security;

import com.rentnow.api.model.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {
    private final SecretKey key;
    private final long expirationMs;

    public JwtService(@Value("${security.jwt.secret:}") String secret, @Value("${security.jwt.expiration-ms}") long expirationMs) {
        if (secret.isBlank()) {
            throw new IllegalStateException("Falta la variable de entorno JWT_SECRET (clave base64 de al menos 32 bytes)");
        }
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expirationMs = expirationMs;
    }

    public String generate(User user) {
        long now = System.currentTimeMillis();
        return Jwts.builder().subject(user.id.toString()).claim("role", user.role)
                .issuedAt(new Date(now)).expiration(new Date(now + expirationMs))
                .signWith(key, Jwts.SIG.HS256).compact();
    }

    /** Lanza si el token no es válido o venció. */
    public UUID subject(String token) {
        return UUID.fromString(Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject());
    }
}
