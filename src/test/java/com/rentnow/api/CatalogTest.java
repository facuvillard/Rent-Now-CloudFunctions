package com.rentnow.api;

import org.junit.jupiter.api.Test;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

class CatalogTest extends IntegrationTest {

    @Test
    void partialUpdateKeepsTheRest() throws Exception {
        var updated = call(owner, patch("/api/complexes/" + complexId), Map.of("instagram", "@donbalon", "averageRating", 5), 200);
        assertThat(updated.get("name").asText()).isEqualTo("Don Balón");
        assertThat(updated.get("averageRating").asDouble()).isZero();
        assertThat(updated.get("schedules")).hasSize(7);
        assertThat(call(owner, get("/api/complexes/my-complexes"), null, 200)).hasSize(1);
        var space = call(owner, patch("/api/spaces/" + spaceId), Map.of("capacity", 10, "floorType", "Sintético"), 200);
        assertThat(space.get("price").asDouble()).isEqualTo(18000);
        assertThat(space.get("capacity").asInt()).isEqualTo(10);
        call(owner, patch("/api/spaces/" + spaceId), Map.of("price", 0), 400);
    }

    @Test
    void searchAndNearby() throws Exception {
        assertThat(call(null, get("/api/complexes?city=córdoba&spaceType=Fútbol 5"), null, 200)).hasSize(1);
        assertThat(call(null, get("/api/complexes?spaceType=Tenis"), null, 200)).isEmpty();
        assertThat(call(null, get("/api/complexes/nearby?lat=-31.4&lng=-64.18&radius=1000"), null, 200)).hasSize(1);
        assertThat(call(null, get("/api/complexes/nearby?lat=-34.6&lng=-58.4&radius=1000"), null, 200)).isEmpty();
    }

    @Test
    void removalKeepsHistory() throws Exception {
        String booking = book(TOMORROW.atTime(20, 0));
        call(owner, delete("/api/spaces/" + spaceId), null, 204);
        call(client, get("/api/bookings/" + booking), null, 200);
        call(client, post("/api/bookings"), bookingBody(TOMORROW.atTime(12, 0), 60), 404);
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

    @Test
    void oneReviewPerFinishedBooking() throws Exception {
        String id = book(TOMORROW.atTime(20, 0));
        var review = Map.of("bookingId", id, "score", 4, "comment", "Muy buena");
        call(client, post("/api/reviews"), review, 409);
        setStatus(owner, id, "CONFIRMADA", 200);
        setStatus(owner, id, "EN_CURSO", 200);
        setStatus(owner, id, "FINALIZADA", 200);
        call(otherClient, post("/api/reviews"), review, 403);
        call(client, post("/api/reviews"), Map.of("bookingId", id, "score", 6), 400);
        call(client, post("/api/reviews"), review, 200);
        call(client, post("/api/reviews"), review, 409);
        assertThat(call(null, get("/api/complexes/" + complexId), null, 200).get("averageRating").asDouble()).isEqualTo(4);
    }

    @Test
    void reports() throws Exception {
        String done = book(TOMORROW.atTime(20, 0));
        setStatus(owner, done, "CONFIRMADA", 200);
        setStatus(owner, done, "EN_CURSO", 200);
        setStatus(owner, done, "FINALIZADA", 200);
        setStatus(owner, book(TOMORROW.atTime(21, 0)), "CANCELADA", 200);
        var dashboard = call(owner, get("/api/complexes/" + complexId + "/reports/dashboard?date=" + TOMORROW), null, 200);
        assertThat(dashboard.get("completed").asInt()).isEqualTo(1);
        assertThat(dashboard.get("unfulfilled").asInt()).isEqualTo(1);
        assertThat(dashboard.get("appBookings").asInt()).isEqualTo(2);
        var range = "/api/complexes/" + complexId + "/reports/occupancy?from=" + TOMORROW + "&to=" + TOMORROW;
        assertThat(call(owner, get(range), null, 200).get("total").asInt()).isEqualTo(1);
        var empty = "/api/complexes/" + complexId + "/reports/occupancy?from=2020-01-01&to=2020-01-31";
        assertThat(call(owner, get(empty), null, 200).get("total").asInt()).isZero();
        assertThat(call(admin, get("/api/admin/reports/ranking?date=" + TOMORROW), null, 200).get(0).get("bookings").asInt()).isEqualTo(2);
    }
}
