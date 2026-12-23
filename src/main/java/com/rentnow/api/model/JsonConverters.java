package com.rentnow.api.model;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;

/** Columnas TEXT que guardan JSON. */
public final class JsonConverters {
    private static final ObjectMapper MAPPER = new ObjectMapper().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    private abstract static class Json<T> implements AttributeConverter<T, String> {
        private final TypeReference<T> type;
        Json(TypeReference<T> type) { this.type = type; }

        @Override public String convertToDatabaseColumn(T value) {
            try { return value == null ? null : MAPPER.writeValueAsString(value); }
            catch (Exception e) { throw new IllegalStateException("No se pudo serializar", e); }
        }

        @Override public T convertToEntityAttribute(String db) {
            try { return db == null || db.isBlank() ? null : MAPPER.readValue(db, type); }
            catch (Exception e) { return null; } // dato heredado ilegible: se trata como vacío
        }
    }

    @Converter public static class Strings extends Json<List<String>> {
        public Strings() { super(new TypeReference<>() {}); }
    }
    @Converter public static class Schedules extends Json<Map<DayOfWeek, DaySchedule>> {
        public Schedules() { super(new TypeReference<>() {}); }
    }
    @Converter public static class Parameters extends Json<BookingParameters> {
        public Parameters() { super(new TypeReference<>() {}); }
    }
}
