package com.rentnow.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentnow.api.model.User;
import com.rentnow.api.repository.UserRepository;
import com.rentnow.api.security.JwtService;
import com.rentnow.api.service.GoogleTokenVerifier;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.PostgreSQLContainer;
import java.time.*;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(IntegrationTest.ClockConfig.class)
abstract class IntegrationTest {
    static final ZoneId ZONE = ZoneId.of("America/Argentina/Cordoba");
    /** Jueves 14/01/2027 a las 10:00 en Argentina. */
    static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 14, 10, 0);
    static final LocalDate TOMORROW = NOW.toLocalDate().plusDays(1);

    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");
    static { POSTGRES.start(); }

    static class MutableClock extends Clock {
        private Instant instant = NOW.atZone(ZONE).toInstant();
        void set(LocalDateTime local) { instant = local.atZone(ZONE).toInstant(); }
        @Override public ZoneId getZone() { return ZONE; }
        @Override public Clock withZone(ZoneId zone) { return Clock.fixed(instant, zone); }
        @Override public Instant instant() { return instant; }
    }

    @TestConfiguration
    static class ClockConfig {
        @Bean @Primary MutableClock testClock() { return new MutableClock(); }
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        r.add("spring.datasource.username", POSTGRES::getUsername);
        r.add("spring.datasource.password", POSTGRES::getPassword);
        r.add("security.jwt.secret", () -> "dGVzdC1rZXktdGVzdC1rZXktdGVzdC1rZXktdGVzdC1rZXk=");
        r.add("app.cors-origins", () -> "http://app.test");
        r.add("app.media-dir", () -> "target/test-uploads");
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate db;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtService jwt;
    @Autowired MutableClock clock;
    @MockBean JavaMailSender mailer;
    @MockBean GoogleTokenVerifier google;

    User admin, owner, otherOwner, client, otherClient;
    String complexId, spaceId;

    @BeforeEach
    void seed() throws Exception {
        db.execute("TRUNCATE users, complexes, complex_owners, spaces, bookings, booking_status_history, reviews, "
                + "notifications, password_reset_tokens, media_files, complex_clients CASCADE");
        clock.set(NOW);
        admin = user("admin@test.com", "ADMIN");
        owner = user("owner@test.com", "OWNER");
        otherOwner = user("other-owner@test.com", "OWNER");
        client = user("client@test.com", "CLIENT");
        otherClient = user("other-client@test.com", "CLIENT");
        complexId = call(owner, post("/api/complexes"), complex("Don Balón", "08:00", "23:00"), 200).get("id").asText();
        call(admin, patch("/api/complexes/" + complexId + "/enabled"), Map.of("enabled", true), 200);
        spaceId = call(owner, post("/api/spaces"), Map.of("complexId", complexId, "name", "Cancha 1",
                "spaceType", "Fútbol 5", "price", 18000), 200).get("id").asText();
    }

    User user(String email, String role) {
        User u = new User();
        u.email = email;
        u.role = role;
        u.firstName = role;
        u.lastName = "Test";
        u.phone = "351000000";
        u.passwordHash = encoder.encode("password123");
        return users.save(u);
    }

    static Map<String, Object> complex(String name, String from, String to) {
        Map<String, Object> schedules = new LinkedHashMap<>();
        for (DayOfWeek day : DayOfWeek.values()) schedules.put(day.name(), Map.of("open", true, "from", from, "to", to));
        return new LinkedHashMap<>(Map.of("name", name, "city", "Córdoba", "province", "Córdoba",
                "latitude", -31.4, "longitude", -64.18, "schedules", schedules));
    }

    JsonNode call(User as, MockHttpServletRequestBuilder request, Object body, int expectedStatus) throws Exception {
        if (as != null) request.header("Authorization", "Bearer " + jwt.generate(as));
        if (body != null) request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body));
        var response = mvc.perform(request).andReturn().getResponse();
        String text = response.getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertThat(response.getStatus()).as(text).isEqualTo(expectedStatus);
        return text.isBlank() ? json.nullNode() : json.readTree(text);
    }

    Map<String, Object> bookingBody(LocalDateTime start, int minutes) {
        return new LinkedHashMap<>(Map.of("spaceId", spaceId, "startTime", start.toString(), "durationMinutes", minutes));
    }

    /** Reserva de un cliente desde la app. */
    String book(LocalDateTime start) throws Exception {
        return call(client, post("/api/bookings"), bookingBody(start, 60), 200).get("id").asText();
    }

    void setStatus(User as, String bookingId, String status, int expected) throws Exception {
        call(as, patch("/api/bookings/" + bookingId + "/status"), Map.of("status", status), expected);
    }
}
