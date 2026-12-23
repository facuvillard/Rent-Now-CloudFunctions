package com.rentnow.api;

import com.rentnow.api.model.BookingStatus;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;

import static com.rentnow.api.model.BookingStatus.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

class CoverageTest extends IntegrationTest {

    private static final Set<String> PUBLIC = Set.of(
            "GET /api/health", "POST /api/auth/register", "POST /api/auth/login", "POST /api/auth/google",
            "POST /api/auth/password/forgot", "POST /api/auth/password/reset", "POST /api/contact",
            "GET /api/complexes", "GET /api/complexes/nearby", "GET /api/complexes/{id}",
            "GET /api/spaces/{id}", "GET /api/spaces/complex/{complexId}", "GET /api/spaces/complex/{complexId}/slots",
            "GET /api/reviews/complex/{complexId}", "GET /api/media/{name}");

    /** Recorre el contrato: un endpoint nuevo que quede abierto sin querer hace fallar esta prueba. */
    @Test
    void everyNonPublicEndpointRequiresASession() throws Exception {
        var paths = json.readTree(mvc.perform(get("/v3/api-docs")).andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8)).get("paths");
        List<String> open = new ArrayList<>();
        int checked = 0;
        for (var entry : (Iterable<Map.Entry<String, com.fasterxml.jackson.databind.JsonNode>>) paths::fields) {
            for (var method : (Iterable<String>) entry.getValue()::fieldNames) {
                String key = method.toUpperCase() + " " + entry.getKey();
                if (PUBLIC.contains(key)) continue;
                String url = Pattern.compile("\\{[^}]+}").matcher(entry.getKey()).replaceAll(UUID.randomUUID().toString());
                int status = mvc.perform(request(HttpMethod.valueOf(method.toUpperCase()), url)).andReturn().getResponse().getStatus();
                if (status != 401) open.add(key + " -> " + status);
                checked++;
            }
        }
        assertThat(checked).isGreaterThan(30);
        assertThat(open).isEmpty();
    }

    @Test
    void everyStatusTransition() {
        Map<BookingStatus, Set<BookingStatus>> allowed = Map.of(
                CREADA, Set.of(CONFIRMADA, CANCELADA),
                CONFIRMADA, Set.of(EN_CURSO, CANCELADA, SIN_CONCURRENCIA),
                EN_CURSO, Set.of(FINALIZADA, SIN_CONCURRENCIA));
        for (var from : values()) {
            for (var to : values()) {
                assertThat(from.canBecome(to)).as(from + " -> " + to).isEqualTo(allowed.getOrDefault(from, Set.of()).contains(to));
            }
        }
    }

    @Test
    void userAdministrationAndDeletionRequest() throws Exception {
        var body = Map.of("email", "renamed@test.com", "firstName", "R", "lastName", "T", "role", "CLIENT");
        assertThat(call(admin, put("/api/users/" + client.id), body, 200).get("email").asText()).isEqualTo("renamed@test.com");
        call(admin, put("/api/users/" + otherClient.id), body, 409);
        call(admin, delete("/api/users/" + otherClient.id), null, 204);
        call(admin, get("/api/users/" + otherClient.id), null, 404);
        call(otherOwner, post("/api/complexes/" + complexId + "/deletion-request"), Map.of("reason", "x"), 403);
        call(owner, post("/api/complexes/" + complexId + "/deletion-request"), Map.of("reason", "Cerramos"), 202);
        org.mockito.Mockito.verify(mailer, org.mockito.Mockito.timeout(3000))
                .send(org.mockito.ArgumentMatchers.any(org.springframework.mail.SimpleMailMessage.class));
    }
}
