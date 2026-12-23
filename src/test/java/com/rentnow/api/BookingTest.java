package com.rentnow.api;

import com.rentnow.api.service.BookingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@Timeout(60)
class BookingTest extends IntegrationTest {
    @Autowired BookingService bookingService;

    private com.fasterxml.jackson.databind.JsonNode slots(LocalDate date, int minutes) throws Exception {
        return call(null, get("/api/spaces/complex/" + complexId + "/slots?date=" + date + "&durationMinutes=" + minutes), null, 200);
    }

    private void schedule(String from, String to) throws Exception {
        call(owner, patch("/api/complexes/" + complexId), Map.of("schedules", complex("x y z", from, to).get("schedules")), 200);
    }

    @Test
    void slotsForARegularDay() throws Exception {
        assertThat(slots(TOMORROW, 60)).hasSize(15);
        assertThat(slots(TOMORROW, 90)).hasSize(14);
        call(null, get("/api/spaces/complex/" + complexId + "/slots?date=" + TOMORROW + "&durationMinutes=45"), null, 400);
    }

    @Test
    void slotsAcrossMidnight() throws Exception {
        schedule("07:00", "00:00");
        assertThat(slots(TOMORROW, 60)).hasSize(17);
        schedule("07:00", "01:00");
        var all = slots(TOMORROW, 60);
        assertThat(all).hasSize(18);
        assertThat(all.get(17).get("startTime").asText()).isEqualTo(TOMORROW.plusDays(1) + "T00:00:00");
        var booked = call(client, post("/api/bookings"), bookingBody(TOMORROW.plusDays(1).atStartOfDay(), 60), 200);
        assertThat(booked.get("bookingDate").asText()).isEqualTo(TOMORROW.toString());
    }

    @Test
    void closedDayHasNoSlots() throws Exception {
        call(owner, patch("/api/complexes/" + complexId), Map.of("schedules", Map.of("FRIDAY", Map.of("open", false))), 200);
        assertThat(slots(TOMORROW, 60)).isEmpty();
    }

    @Test
    void overlapIsRejected() throws Exception {
        book(TOMORROW.atTime(20, 0));
        call(otherClient, post("/api/bookings"), bookingBody(TOMORROW.atTime(19, 0), 120), 409);
        assertThat(slots(TOMORROW, 60).get(12).get("availableSpaceIds")).isEmpty();
    }

    @Test
    void concurrentRequestsCreateOnlyOne() throws Exception {
        var pool = Executors.newFixedThreadPool(8);
        var start = new CountDownLatch(1);
        List<Future<Integer>> results = new ArrayList<>();
        String token = jwt.generate(client);
        String body = json.writeValueAsString(bookingBody(TOMORROW.atTime(18, 0), 60));
        for (int i = 0; i < 8; i++) {
            results.add(pool.submit(() -> {
                start.await();
                return mvc.perform(post("/api/bookings").header("Authorization", "Bearer " + token)
                        .contentType("application/json").content(body)).andReturn().getResponse().getStatus();
            }));
        }
        start.countDown();
        List<Integer> statuses = new ArrayList<>();
        for (var r : results) statuses.add(r.get());
        pool.shutdown();
        assertThat(statuses).containsOnly(200, 409).containsOnlyOnce(200);
    }

    @Test
    void serverDecidesAmountClientAndStatus() throws Exception {
        var body = bookingBody(TOMORROW.atTime(20, 0), 90);
        body.put("amount", 1);
        body.put("clientName", "Otra persona");
        body.put("status", "CONFIRMADA");
        var b = call(client, post("/api/bookings"), body, 200);
        assertThat(b.get("amount").asDouble()).isEqualTo(27000);
        assertThat(b.get("clientName").asText()).isEqualTo("CLIENT Test");
        assertThat(b.get("status").asText()).isEqualTo("CREADA");
        call(client, post("/api/bookings"), bookingBody(NOW.minusDays(1), 60), 400);
        call(client, post("/api/bookings"), bookingBody(TOMORROW.atTime(3, 0), 60), 400);
        var wrong = bookingBody(TOMORROW.atTime(12, 0), 60);
        wrong.put("complexId", UUID.randomUUID().toString());
        call(client, post("/api/bookings"), wrong, 400);
    }

    @Test
    void counterBookingUsesComplexClient() throws Exception {
        var saved = call(owner, post("/api/complexes/" + complexId + "/clients"), Map.of("firstName", "Juan", "phone", "3511"), 200);
        assertThat(call(owner, get("/api/complexes/" + complexId + "/clients?phone=3511"), null, 200)).hasSize(1);
        var body = bookingBody(TOMORROW.atTime(20, 0), 60);
        body.put("complexClientId", saved.get("id").asText());
        var b = call(owner, post("/api/bookings"), body, 200);
        assertThat(b.get("status").asText()).isEqualTo("CONFIRMADA");
        assertThat(b.get("clientName").asText()).isEqualTo("Juan");
        assertThat(b.get("appBooking").asBoolean()).isFalse();
        call(otherOwner, post("/api/bookings"), body, 403);
    }

    @Test
    void stateMachine() throws Exception {
        String id = book(TOMORROW.atTime(20, 0));
        setStatus(owner, id, "FINALIZADA", 409);
        setStatus(owner, id, "CONFIRMADA", 200);
        setStatus(owner, id, "EN_CURSO", 200);
        setStatus(owner, id, "CANCELADA", 409);
        setStatus(owner, id, "FINALIZADA", 200);
        setStatus(owner, id, "CONFIRMADA", 409);
        String noShow = book(TOMORROW.atTime(22, 0));
        setStatus(owner, noShow, "CONFIRMADA", 200);
        setStatus(client, noShow, "SIN_CONCURRENCIA", 403);
        setStatus(owner, noShow, "SIN_CONCURRENCIA", 200);
        setStatus(owner, book(TOMORROW.atTime(10, 0)), "CANCELADA", 200);
        verify(mailer, timeout(3000).atLeast(3)).send(any(org.springframework.mail.SimpleMailMessage.class));
    }

    @Test
    void cancellationDeadlineAndHistory() throws Exception {
        String id = book(NOW.toLocalDate().atTime(15, 0));
        clock.set(NOW.toLocalDate().atTime(13, 30));
        setStatus(client, id, "CANCELADA", 409);
        clock.set(NOW);
        call(client, patch("/api/bookings/" + id + "/status"), Map.of("status", "CANCELADA", "reason", "No llego"), 200);
        var history = call(client, get("/api/bookings/" + id), null, 200).get("history");
        assertThat(history).hasSize(2);
        assertThat(history.get(1).get("reason").asText()).isEqualTo("No llego");
    }

    @Test
    void automaticTransitionsUseArgentinaTime() throws Exception {
        TimeZone previous = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            String confirmed = book(TOMORROW.atTime(20, 0));
            setStatus(owner, confirmed, "CONFIRMADA", 200);
            String pending = book(TOMORROW.atTime(22, 0));
            clock.set(TOMORROW.atTime(19, 59));
            bookingService.applyAutomaticTransitions();
            assertThat(state(confirmed)).isEqualTo("CONFIRMADA");
            clock.set(TOMORROW.atTime(20, 0));
            bookingService.applyAutomaticTransitions();
            assertThat(state(confirmed)).isEqualTo("EN_CURSO");
            assertThat(state(pending)).isEqualTo("CREADA");
            clock.set(TOMORROW.atTime(21, 0));
            bookingService.applyAutomaticTransitions();
            assertThat(state(confirmed)).isEqualTo("FINALIZADA");
            assertThat(state(pending)).isEqualTo("CANCELADA");
        } finally {
            TimeZone.setDefault(previous);
        }
    }

    private String state(String id) throws Exception {
        return call(owner, get("/api/bookings/" + id), null, 200).get("status").asText();
    }

    @Test
    void paymentAndSeries() throws Exception {
        String id = book(TOMORROW.atTime(20, 0));
        assertThat(call(owner, patch("/api/bookings/" + id + "/payment"), Map.of("paid", true), 200).get("paid").asBoolean()).isTrue();
        call(client, patch("/api/bookings/" + id + "/payment"), Map.of("paid", true), 403);

        var first = bookingBody(TOMORROW.minusWeeks(0).atTime(21, 0), 60);
        first.put("clientName", "Los jueves");
        var series = Map.of("booking", first, "until", TOMORROW.plusWeeks(3).toString());
        var taken = bookingBody(TOMORROW.plusWeeks(2).atTime(21, 0), 60);
        taken.put("clientName", "Otro");
        String blocker = call(owner, post("/api/bookings"), taken, 200).get("id").asText();
        var conflict = call(owner, post("/api/bookings/series"), series, 409);
        assertThat(conflict.get("errors").has(TOMORROW.plusWeeks(2).toString())).isTrue();
        assertThat(db.queryForObject("select count(*) from bookings where series_id is not null", Integer.class)).isZero();
        setStatus(owner, blocker, "CANCELADA", 200);
        assertThat(call(owner, post("/api/bookings/series"), series, 200)).hasSize(4);
        call(client, post("/api/bookings/series"), series, 403);
    }
}
