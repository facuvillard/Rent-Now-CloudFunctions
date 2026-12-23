package com.rentnow.api;

import com.rentnow.api.service.GoogleTokenVerifier;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mock.web.MockMultipartFile;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

class AccountAndMediaTest extends IntegrationTest {

    private SimpleMailMessage lastMail() {
        var captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailer, timeout(3000).atLeastOnce()).send(captor.capture());
        return captor.getValue();
    }

    private String tokenFromMail() {
        String text = lastMail().getText();
        return text.substring(text.indexOf("token=") + 6).trim();
    }

    @Test
    void googleLogin() throws Exception {
        when(google.verify("good")).thenReturn(Optional.of(new GoogleTokenVerifier.Identity("g@test.com", "Gi", "Test")));
        when(google.verify("bad")).thenReturn(Optional.empty());
        var session = call(null, post("/api/auth/google"), Map.of("idToken", "good"), 200);
        assertThat(session.at("/user/role").asText()).isEqualTo("CLIENT");
        assertThat(session.at("/user/profileComplete").asBoolean()).isFalse();
        call(null, post("/api/auth/google"), Map.of("idToken", "bad"), 401);
    }

    @Test
    void passwordResetLinkWorksOnceAndExpires() throws Exception {
        call(null, post("/api/auth/password/forgot"), Map.of("email", "nobody@test.com"), 200);
        call(null, post("/api/auth/password/forgot"), Map.of("email", "client@test.com"), 200);
        String token = tokenFromMail();
        var body = Map.of("token", token, "password", "newpassword1");
        call(null, post("/api/auth/password/reset"), body, 200);
        call(null, post("/api/auth/password/reset"), body, 400);
        call(null, post("/api/auth/login"), Map.of("email", "client@test.com", "password", "newpassword1"), 200);
        clearInvocations(mailer);
        call(null, post("/api/auth/password/forgot"), Map.of("email", "client@test.com"), 200);
        String late = tokenFromMail();
        clock.set(NOW.plusMinutes(61));
        call(null, post("/api/auth/password/reset"), Map.of("token", late, "password", "newpassword2"), 400);
    }

    @Test
    void adminCreatesUsersWithoutPassword() throws Exception {
        call(admin, post("/api/users"), Map.of("email", "made@test.com", "firstName", "M", "lastName", "T", "role", "OWNER"), 200);
        assertThat(lastMail().getTo()).containsExactly("made@test.com");
        assertThat(db.queryForObject("select password_hash from users where email='made@test.com'", String.class)).isNull();
        call(null, post("/api/auth/login"), Map.of("email", "made@test.com", "password", "password123"), 401);
    }

    @Test
    void contactIsRateLimitedAndRecipientIsFixed() throws Exception {
        clock.set(NOW.plusDays(30));
        var body = Map.of("name", "n", "email", "x@test.com", "subject", "s", "message", "m", "to", "victim@test.com");
        for (int i = 0; i < 5; i++) call(null, post("/api/contact"), body, 202);
        call(null, post("/api/contact"), body, 429);
        assertThat(lastMail().getTo()).containsExactly("contacto@rentnow.local");
        call(owner, post("/api/help"), Map.of("subject", "s", "message", "m"), 202);
        call(null, post("/api/help"), Map.of("subject", "s", "message", "m"), 401);
    }

    @Test
    void mailFailureDoesNotUndoTheConfirmation() throws Exception {
        doThrow(new org.springframework.mail.MailSendException("caído")).when(mailer).send(any(SimpleMailMessage.class));
        String id = book(TOMORROW.atTime(20, 0));
        setStatus(owner, id, "CONFIRMADA", 200);
        lastMail();
        assertThat(call(owner, get("/api/bookings/" + id), null, 200).get("status").asText()).isEqualTo("CONFIRMADA");
    }

    @Test
    void mediaUploadValidatesContentAndOwnership() throws Exception {
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10, 0, 0};
        String ok = mvc.perform(multipart("/api/media").file(new MockMultipartFile("file", "a.png", "image/png", png))
                .header("Authorization", "Bearer " + jwt.generate(owner))).andReturn().getResponse().getContentAsString();
        String path = java.net.URI.create(json.readTree(ok).get("url").asText()).getPath();
        assertThat(mvc.perform(get(path)).andReturn().getResponse().getContentAsByteArray()).isEqualTo(png);

        var fake = new MockMultipartFile("file", "a.png", "image/png", "<script>".getBytes());
        assertThat(mvc.perform(multipart("/api/media").file(fake).header("Authorization", "Bearer " + jwt.generate(owner)))
                .andReturn().getResponse().getStatus()).isEqualTo(400);
        assertThat(mvc.perform(multipart("/api/media").file(new MockMultipartFile("file", "a.png", "image/png", png))
                .header("Authorization", "Bearer " + jwt.generate(client))).andReturn().getResponse().getStatus()).isEqualTo(403);
        call(otherOwner, delete(path), null, 403);
        call(owner, delete(path), null, 204);
        call(null, get(path), null, 404);
    }
}
