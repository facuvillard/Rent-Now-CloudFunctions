package com.rentnow.api;

import com.rentnow.api.security.JwtService;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

class PlatformTest extends IntegrationTest {

    @Test
    void refusesToStartWithoutSigningKey() {
        assertThatThrownBy(() -> new JwtService("", 1000)).hasMessageContaining("JWT_SECRET");
    }

    @Test
    void publishedContractIsUpToDate() throws Exception {
        String actual = json.writerWithDefaultPrettyPrinter().writeValueAsString(
                json.readTree(mvc.perform(get("/v3/api-docs")).andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8))) + "\n";
        Path file = Path.of("openapi.json");
        if (Boolean.getBoolean("openapi.update")) Files.writeString(file, actual);
        assertThat(json.readTree(Files.readString(file))).as("regenerar con: mvn test -Dopenapi.update=true")
                .isEqualTo(json.readTree(actual));
    }

    @Test
    void migratesAnExistingDatabaseKeepingData() throws Exception {
        db.execute("DROP DATABASE IF EXISTS legacy");
        db.execute("CREATE DATABASE legacy");
        var source = new DriverManagerDataSource(POSTGRES.getJdbcUrl().replace("/" + POSTGRES.getDatabaseName(), "/legacy"),
                POSTGRES.getUsername(), POSTGRES.getPassword());
        var legacy = new JdbcTemplate(source);
        legacy.execute(Files.readString(Path.of("src/main/resources/db/migration/V1__initial_schema.sql")));
        legacy.execute("""
                INSERT INTO complexes (id, name, schedules, booking_parameters) VALUES
                ('c0000000-0000-0000-0000-000000000009', 'Viejo',
                 '{"Lunes":{"abre":true,"desde":"08:00","hasta":"23:00"}}', '{"seña":50,"tiempoCancelacion":24}')""");
        legacy.execute("""
                INSERT INTO spaces (id, complex_id, name, space_type, price) VALUES
                ('b0000000-0000-0000-0000-000000000009', 'c0000000-0000-0000-0000-000000000009', 'c', 'Pádel', 10)""");
        legacy.execute("""
                INSERT INTO bookings (complex_id, space_id, start_time, end_time, booking_date, duration_hours, current_status) VALUES
                ('c0000000-0000-0000-0000-000000000009', 'b0000000-0000-0000-0000-000000000009',
                 '2026-01-05 10:00', '2026-01-05 12:00', '2026-01-05', 2, 'EN_HORARIO')""");
        String[] states = {"CREADA", "CONFIRMADA", "FINALIZADA", "SIN_CONCURRENCIA", "CANCELADA"};
        for (int i = 0; i < states.length; i++) {
            legacy.update("""
                    INSERT INTO bookings (complex_id, space_id, start_time, end_time, booking_date, duration_hours, current_status) VALUES
                    ('c0000000-0000-0000-0000-000000000009', 'b0000000-0000-0000-0000-000000000009',
                     ?::timestamp, ?::timestamp, '2026-01-06', 1, ?)""",
                    "2026-01-06 1" + i + ":00", "2026-01-06 1" + i + ":59", states[i]);
        }

        Flyway.configure().dataSource(source).baselineOnMigrate(true).baselineVersion("1")
                .locations("classpath:db/migration").load().migrate();

        assertThat(legacy.queryForList("select current_status || duration_minutes from bookings order by start_time", String.class))
                .containsExactly("CONFIRMADA120", "CONFIRMADA60", "CONFIRMADA60", "CONFIRMADA60", "CONFIRMADA60", "CANCELADA60");
        assertThat(legacy.queryForObject("select turn_minutes from spaces", Integer.class)).isEqualTo(60);
        assertThat(legacy.queryForObject("select schedules::jsonb->'MONDAY'->>'from' from complexes", String.class)).isEqualTo("08:00");
        assertThat(legacy.queryForObject("select booking_parameters::jsonb->>'cancellationHours' from complexes", String.class)).isEqualTo("24");
    }
}
