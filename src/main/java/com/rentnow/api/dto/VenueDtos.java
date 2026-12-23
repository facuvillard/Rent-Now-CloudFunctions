package com.rentnow.api.dto;

import com.rentnow.api.model.*;
import jakarta.validation.constraints.*;
import java.time.DayOfWeek;
import java.util.*;

public final class VenueDtos {
    /** En una actualización los campos ausentes no se modifican. */
    public record ComplexInput(@Size(min = 3, max = 80) String name, String phone, String province, String city,
                               String neighborhood, String street, String number, List<String> photos,
                               Map<DayOfWeek, DaySchedule> schedules,
                               @DecimalMin("-90") @DecimalMax("90") Double latitude,
                               @DecimalMin("-180") @DecimalMax("180") Double longitude) {}

    public record ComplexResponse(UUID id, String name, String phone, String province, String city, String neighborhood,
                                  String street, String number, List<String> photos, Map<DayOfWeek, DaySchedule> schedules,
                                  boolean enabled, List<String> spaceTypes,
                                  Double latitude, Double longitude) {
        public static ComplexResponse of(Complex c, List<String> spaceTypes) {
            return new ComplexResponse(c.id, c.name, c.phone, c.province, c.city, c.neighborhood, c.street, c.number,
                    c.photos == null ? List.of() : c.photos, c.schedules == null ? Map.of() : c.schedules,
                    c.enabled, spaceTypes, c.latitude, c.longitude);
        }
    }

    public record SpaceInput(UUID complexId, @Size(min = 1) String name, @Size(min = 1) String spaceType,
                             @Positive Double price, Integer turnMinutes,
                             @Pattern(regexp = "Disponible|Mantenimiento") String status, List<String> photos) {}

    public record SpaceResponse(UUID id, UUID complexId, String name, String spaceType, double price, int turnMinutes,
                                String status, List<String> photos) {
        public static SpaceResponse of(Space s) {
            return new SpaceResponse(s.id, s.complex.id, s.name, s.spaceType, s.price, s.turnMinutes, s.status,
                    s.photos == null ? List.of() : s.photos);
        }
    }
}
