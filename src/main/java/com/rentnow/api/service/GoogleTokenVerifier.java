package com.rentnow.api.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.rentnow.api.config.AppProperties;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@Component
public class GoogleTokenVerifier {
    public record Identity(String email, String firstName, String lastName) {}

    private final String clientId;

    GoogleTokenVerifier(AppProperties props) { this.clientId = props.googleClientId(); }

    public Optional<Identity> verify(String idToken) {
        if (clientId == null || clientId.isBlank()) return Optional.empty();
        try {
            GoogleIdToken token = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                    .setAudience(List.of(clientId)).build().verify(idToken);
            if (token == null || !Boolean.TRUE.equals(token.getPayload().getEmailVerified())) return Optional.empty();
            var p = token.getPayload();
            return Optional.of(new Identity(p.getEmail(), (String) p.get("given_name"), (String) p.get("family_name")));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
