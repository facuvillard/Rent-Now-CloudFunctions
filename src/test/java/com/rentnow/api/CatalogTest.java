package com.rentnow.api;

import org.junit.jupiter.api.Test;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

class CatalogTest extends IntegrationTest {

    @Test
    void partialUpdateKeepsTheRest() throws Exception {
        var updated = call(owner, patch("/api/complexes/" + complexId), Map.of("phone", "3514440000", "enabled", false), 200);
        assertThat(updated.get("name").asText()).isEqualTo("Don Balón");
        assertThat(updated.get("enabled").asBoolean()).isTrue();
        assertThat(updated.get("schedules")).hasSize(7);
        assertThat(call(owner, get("/api/complexes/my-complexes"), null, 200)).hasSize(1);
        var space = call(owner, patch("/api/spaces/" + spaceId), Map.of("turnMinutes", 90), 200);
        assertThat(space.get("price").asDouble()).isEqualTo(18000);
        assertThat(space.get("turnMinutes").asInt()).isEqualTo(90);
        call(owner, patch("/api/spaces/" + spaceId), Map.of("price", 0), 400);
    }

    @Test
    void location() throws Exception {
        String url = "/api/complexes/" + complexId;
        call(owner, patch(url), Map.of("latitude", -31.37, "longitude", -64.23), 200);
        call(owner, patch(url), Map.of("phone", "3514440000"), 200);
        call(owner, patch(url), Map.of("latitude", -30.0), 400);
        call(owner, patch(url), Map.of("latitude", 91, "longitude", 0), 400);
        call(owner, patch(url), Map.of("latitude", 0, "longitude", -181), 400);
        var saved = call(null, get(url), null, 200);
        assertThat(saved.get("latitude").asDouble()).isEqualTo(-31.37);
        assertThat(saved.get("longitude").asDouble()).isEqualTo(-64.23);
    }

    @Test
    void searchByCityAndSport() throws Exception {
        assertThat(call(null, get("/api/complexes?city=córdoba&spaceType=Fútbol 5"), null, 200)).hasSize(1);
        assertThat(call(null, get("/api/complexes?spaceType=Tenis"), null, 200)).isEmpty();
        assertThat(call(null, get("/api/complexes?city=Salta"), null, 200)).isEmpty();
    }

    @Test
    void removalKeepsHistory() throws Exception {
        String booking = book(TOMORROW.atTime(20, 0));
        call(owner, delete("/api/spaces/" + spaceId), null, 204);
        call(client, get("/api/bookings/" + booking), null, 200);
        call(client, post("/api/bookings"), bookingBody(TOMORROW.atTime(12, 0)), 404);
        call(owner, delete("/api/complexes/" + complexId), null, 204);
        call(null, get("/api/complexes/" + complexId), null, 404);
        assertThat(call(client, get("/api/bookings/my-bookings"), null, 200)).hasSize(1);
    }

    @Test
    void newComplexIsHiddenUntilAnAdminEnablesIt() throws Exception {
        var created = call(owner, post("/api/complexes"), complex("La Bombonerita", "08:00", "23:00"), 200);
        assertThat(created.get("enabled").asBoolean()).isFalse();
        String id = created.get("id").asText();
        assertThat(call(null, get("/api/complexes"), null, 200).findValuesAsText("id")).doesNotContain(id);
        call(null, get("/api/complexes/" + id), null, 404);
        call(admin, patch("/api/complexes/" + id + "/enabled"), Map.of("enabled", true), 200);
        assertThat(call(null, get("/api/complexes"), null, 200).findValuesAsText("id")).contains(id);
        call(null, get("/api/complexes/" + id), null, 200);
    }

    @Test
    void adminDisablesAComplex() throws Exception {
        call(admin, patch("/api/complexes/" + complexId + "/enabled"), Map.of("enabled", false), 200);
        assertThat(call(null, get("/api/complexes"), null, 200)).isEmpty();
        call(null, get("/api/complexes/" + complexId), null, 404);
        assertThat(call(admin, get("/api/admin/complexes"), null, 200)).hasSize(1);
    }

}
