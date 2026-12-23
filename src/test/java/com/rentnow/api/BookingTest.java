package com.rentnow.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.time.LocalDate;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import java.util.*;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@Timeout(60)
class BookingTest extends IntegrationTest {
    private com.fasterxml.jackson.databind.JsonNode slots(LocalDate date) throws Exception {
        return call(null, get("/api/spaces/complex/" + complexId + "/slots?date=" + date), null, 200);
    }

    private void schedule(String from, String to) throws Exception {
        call(owner, patch("/api/complexes/" + complexId), Map.of("schedules", complex("x y z", from, to).get("schedules")), 200);
    }

    private void turns(int minutes) throws Exception {
        call(owner, patch("/api/spaces/" + spaceId), Map.of("turnMinutes", minutes), 200);
    }

    private SimpleMailMessage[] mails(int expected) {
        var captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailer, timeout(3000).times(expected)).send(captor.capture());
        return captor.getAllValues().toArray(SimpleMailMessage[]::new);
    }

    private static List<String> recipients(SimpleMailMessage[] mails) {
        return Arrays.stream(mails).map(m -> m.getTo()[0]).toList();
    }

    @Test
    void slotsForARegularDay() throws Exception {
        assertThat(slots(TOMORROW)).hasSize(15);
    }

    @Test
    void theCourtDefinesTheDuration() throws Exception {
        turns(90);
        var all = slots(TOMORROW);
        assertThat(all).hasSize(14);
        assertThat(all.get(0).get("endTime").asText()).isEqualTo(TOMORROW + "T09:30:00");
        assertThat(all.get(13).get("endTime").asText()).isEqualTo(TOMORROW + "T22:30:00");
        var body = bookingBody(TOMORROW.atTime(20, 0));
        body.put("durationMinutes", 60);
        var booked = call(client, post("/api/bookings"), body, 200);
        assertThat(booked.get("durationMinutes").asInt()).isEqualTo(90);
        assertThat(booked.get("amount").asDouble()).isEqualTo(27000);
        call(client, post("/api/bookings"), bookingBody(TOMORROW.atTime(22, 0)), 400);
        call(owner, patch("/api/spaces/" + spaceId), Map.of("turnMinutes", 45), 400);
    }

    @Test
    void courtsWithDifferentDurations() throws Exception {
        String padel = call(owner, post("/api/spaces"), Map.of("complexId", complexId, "name", "Pádel",
                "spaceType", "Pádel", "price", 1000, "turnMinutes", 120), 200).get("id").asText();
        var all = slots(TOMORROW);
        assertThat(all).hasSize(29);
        assertThat(all.get(0).get("availableSpaceIds").get(0).asText()).isEqualTo(spaceId);
        assertThat(all.get(1).get("availableSpaceIds").get(0).asText()).isEqualTo(padel);
    }

    @Test
    void slotsAcrossMidnight() throws Exception {
        schedule("07:00", "00:00");
        assertThat(slots(TOMORROW)).hasSize(17);
        schedule("07:00", "01:00");
        var all = slots(TOMORROW);
        assertThat(all).hasSize(18);
        assertThat(all.get(17).get("startTime").asText()).isEqualTo(TOMORROW.plusDays(1) + "T00:00:00");
        var booked = call(client, post("/api/bookings"), bookingBody(TOMORROW.plusDays(1).atStartOfDay()), 200);
        assertThat(booked.get("bookingDate").asText()).isEqualTo(TOMORROW.toString());
    }

    @Test
    void closedDayHasNoSlots() throws Exception {
        call(owner, patch("/api/complexes/" + complexId), Map.of("schedules", Map.of("FRIDAY", Map.of("open", false))), 200);
        assertThat(slots(TOMORROW)).isEmpty();
    }

    @Test
    void overlapIsRejected() throws Exception {
        book(TOMORROW.atTime(20, 0));
        turns(120);
        call(otherClient, post("/api/bookings"), bookingBody(TOMORROW.atTime(19, 0)), 409);
    }

    @Test
    void concurrentRequestsCreateOnlyOne() throws Exception {
        var pool = Executors.newFixedThreadPool(8);
        var start = new CountDownLatch(1);
        List<Future<Integer>> results = new ArrayList<>();
        String token = jwt.generate(client);
        String body = json.writeValueAsString(bookingBody(TOMORROW.atTime(18, 0)));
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
        var body = bookingBody(TOMORROW.atTime(20, 0));
        body.put("amount", 1);
        body.put("clientName", "Otra persona");
        body.put("status", "CANCELADA");
        var b = call(client, post("/api/bookings"), body, 200);
        assertThat(b.get("amount").asDouble()).isEqualTo(18000);
        assertThat(b.get("clientName").asText()).isEqualTo("CLIENT Test");
        assertThat(b.get("status").asText()).isEqualTo("CONFIRMADA");
        call(client, post("/api/bookings"), bookingBody(NOW.minusDays(1)), 400);
        call(client, post("/api/bookings"), bookingBody(TOMORROW.atTime(3, 0)), 400);
        var wrong = bookingBody(TOMORROW.atTime(12, 0));
        wrong.put("complexId", UUID.randomUUID().toString());
        call(client, post("/api/bookings"), wrong, 400);
    }

    @Test
    void counterBookingKeepsTypedData() throws Exception {
        var body = bookingBody(TOMORROW.atTime(20, 0));
        call(owner, post("/api/bookings"), body, 400);
        body.put("clientName", "Juan");
        body.put("clientPhone", "3511");
        var b = call(owner, post("/api/bookings"), body, 200);
        assertThat(b.get("clientName").asText()).isEqualTo("Juan");
        assertThat(b.get("clientPhone").asText()).isEqualTo("3511");
        assertThat(b.get("appBooking").asBoolean()).isFalse();
        call(otherOwner, post("/api/bookings"), body, 403);
    }

    @Test
    void cancelledIsFinal() throws Exception {
        String id = book(TOMORROW.atTime(20, 0));
        setStatus(owner, id, "CONFIRMADA", 409);
        setStatus(owner, id, "CANCELADA", 200);
        setStatus(owner, id, "CANCELADA", 409);
        setStatus(owner, id, "CONFIRMADA", 409);
        book(TOMORROW.atTime(20, 0));
    }

    @Test
    void clientCancelsUpToTwoHoursBefore() throws Exception {
        String id = book(NOW.toLocalDate().atTime(15, 0));
        clock.set(NOW.toLocalDate().atTime(13, 30));
        setStatus(client, id, "CANCELADA", 409);
        clock.set(NOW.toLocalDate().atTime(13, 0));
        setStatus(client, id, "CANCELADA", 200);
    }

    @Test
    void ownerHearsAboutAppBookingsAndClientCancellations() throws Exception {
        String id = book(TOMORROW.atTime(20, 0));
        assertThat(recipients(mails(2))).containsExactlyInAnyOrder("client@test.com", "owner@test.com");
        clearInvocations(mailer);
        call(client, patch("/api/bookings/" + id + "/status"), Map.of("status", "CANCELADA", "reason", "No llego"), 200);
        var sent = mails(2);
        assertThat(recipients(sent)).containsExactlyInAnyOrder("client@test.com", "owner@test.com");
        assertThat(sent[0].getText()).contains("No llego");
        String other = book(TOMORROW.atTime(21, 0));
        mails(4);
        clearInvocations(mailer);
        setStatus(owner, other, "CANCELADA", 200);
        assertThat(recipients(mails(1))).containsExactly("client@test.com");
    }

    @Test
    void paymentAndSeries() throws Exception {
        String id = book(TOMORROW.atTime(20, 0));
        assertThat(call(owner, patch("/api/bookings/" + id + "/payment"), Map.of("paid", true), 200).get("paid").asBoolean()).isTrue();
        call(client, patch("/api/bookings/" + id + "/payment"), Map.of("paid", true), 403);

        var first = bookingBody(TOMORROW.atTime(21, 0));
        first.put("clientName", "Los jueves");
        var series = Map.of("booking", first, "until", TOMORROW.plusWeeks(3).toString());
        var taken = bookingBody(TOMORROW.plusWeeks(2).atTime(21, 0));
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
