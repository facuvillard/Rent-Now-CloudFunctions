package com.rentnow.api;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SecurityTest extends IntegrationTest {

    @Test
    void anonymousCannotModifyOrList() throws Exception {
        call(null, delete("/api/complexes/" + complexId), null, 401);
        call(null, get("/api/users"), null, 401);
        call(null, get("/api/complexes/my-complexes"), null, 401);
        call(null, get("/api/bookings/complex/" + complexId), null, 401);
        call(null, get("/api/complexes/" + complexId + "/clients"), null, 401);
        call(null, get("/api/complexes/" + complexId), null, 200);
    }

    @Test
    void ownersOnlyManageTheirOwn() throws Exception {
        call(otherOwner, patch("/api/complexes/" + complexId), Map.of("name", "Robado"), 403);
        call(otherOwner, delete("/api/spaces/" + spaceId), null, 403);
        call(otherOwner, get("/api/bookings/complex/" + complexId), null, 403);
        call(otherOwner, get("/api/complexes/" + complexId + "/clients"), null, 403);
        call(otherOwner, get("/api/complexes/" + complexId + "/reports/dashboard?date=" + TOMORROW), null, 403);
        call(client, post("/api/complexes"), complex("x y z", "08:00", "23:00"), 403);
        call(admin, patch("/api/complexes/" + complexId), Map.of("name", "Editado por admin"), 200);
    }

    @Test
    void clientsOnlySeeTheirBookings() throws Exception {
        String id = book(TOMORROW.atTime(20, 0));
        call(otherClient, get("/api/bookings/" + id), null, 403);
        setStatus(otherClient, id, "CANCELADA", 403);
        setStatus(client, id, "CONFIRMADA", 403);
        String notification = call(owner, get("/api/notifications"), null, 200).get(0).get("id").asText();
        call(client, patch("/api/notifications/" + notification + "/read"), null, 403);
        call(owner, patch("/api/notifications/" + notification + "/read"), null, 204);
    }

    @Test
    void administrationIsForAdmins() throws Exception {
        call(owner, get("/api/users"), null, 403);
        call(owner, patch("/api/complexes/" + complexId + "/enabled"), Map.of("enabled", false), 403);
        call(owner, get("/api/admin/reports/ranking?date=" + TOMORROW), null, 403);
        call(admin, get("/api/users"), null, 200);
    }

    @Test
    void noHashesNorOwnersAreExposed() throws Exception {
        String catalog = call(null, get("/api/complexes"), null, 200).toString();
        assertThat(catalog).doesNotContain("owners", "owner@test.com", "password", "$2a$");
        assertThat(call(admin, get("/api/users"), null, 200).toString()).doesNotContain("password", "$2a$");
        assertThat(call(client, get("/api/auth/me"), null, 200).toString()).doesNotContain("password", "$2a$");
    }

    @Test
    void errorsAreUniform() throws Exception {
        var missing = call(owner, post("/api/bookings"), Map.of("spaceId", spaceId), 400);
        assertThat(missing.get("errors").has("startTime")).isTrue();
        call(owner, get("/api/bookings/not-a-uuid"), null, 400);
        call(owner, get("/api/bookings/" + java.util.UUID.randomUUID()), null, 404);
    }

    @Test
    void corsOnlyForConfiguredOrigins() throws Exception {
        mvc.perform(options("/api/complexes").header("Origin", "http://app.test").header("Access-Control-Request-Method", "GET"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://app.test"));
        mvc.perform(options("/api/complexes").header("Origin", "http://evil.test").header("Access-Control-Request-Method", "GET"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void registrationAndLogin() throws Exception {
        Map<String, Object> body = new java.util.HashMap<>(Map.of("email", "New@Test.com", "password", "password123",
                "firstName", "A", "lastName", "B", "phone", "3517778888", "role", "ADMIN"));
        call(null, post("/api/auth/register"), body, 400);
        body.put("role", "CLIENT");
        var session = call(null, post("/api/auth/register"), body, 200);
        assertThat(session.at("/user/phone").asText()).isEqualTo("3517778888");
        var unknown = call(null, post("/api/auth/login"), Map.of("email", "nobody@test.com", "password", "password123"), 401);
        var wrong = call(null, post("/api/auth/login"), Map.of("email", "new@test.com", "password", "wrongpass1"), 401);
        assertThat(unknown).isEqualTo(wrong);
    }

    @Test
    void disabledAccountsAreRejectedEvenWithOldToken() throws Exception {
        call(admin, patch("/api/users/" + client.id + "/enabled"), Map.of("enabled", false), 200);
        client.enabled = false;
        call(client, get("/api/auth/me"), null, 401);
        call(null, post("/api/auth/login"), Map.of("email", "client@test.com", "password", "password123"), 401);
    }

    @Test
    void profileUpdateCannotChangeRole() throws Exception {
        var updated = call(client, put("/api/auth/me"), Map.of("city", "Villa María", "role", "ADMIN", "enabled", false), 200);
        assertThat(updated.get("role").asText()).isEqualTo("CLIENT");
        assertThat(updated.get("enabled").asBoolean()).isTrue();
        assertThat(updated.get("city").asText()).isEqualTo("Villa María");
        mvc.perform(put("/api/auth/me").contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isUnauthorized());
    }
}
