package com.rentnow.api.dto;

import com.rentnow.api.model.*;
import jakarta.validation.constraints.*;
import java.time.DayOfWeek;
import java.util.*;

public final class VenueDtos {
    /** En una actualización los campos ausentes no se modifican. */
    public record ComplexInput(@Size(min = 3, max = 80) String name, String phone, @Email String email, String province,
                               String city, String neighborhood, String street, String number,
                               @DecimalMin("-90") @DecimalMax("90") Double latitude,
                               @DecimalMin("-180") @DecimalMax("180") Double longitude,
                               String instagram, String facebook, String twitter, List<String> photos,
                               Map<DayOfWeek, DaySchedule> schedules, BookingParameters bookingParameters) {}

    public record ComplexResponse(UUID id, String name, String phone, String email, String province, String city,
                                  String neighborhood, String street, String number, Double latitude, Double longitude,
                                  String instagram, String facebook, String twitter, List<String> photos,
                                  Map<DayOfWeek, DaySchedule> schedules, BookingParameters bookingParameters,
                                  double averageRating, boolean enabled, List<String> spaceTypes) {
        public static ComplexResponse of(Complex c, List<String> spaceTypes) {
            return new ComplexResponse(c.id, c.name, c.phone, c.email, c.province, c.city, c.neighborhood, c.street,
                    c.number, c.latitude, c.longitude, c.instagram, c.facebook, c.twitter,
                    c.photos == null ? List.of() : c.photos, c.schedules == null ? Map.of() : c.schedules,
                    c.bookingParameters, c.averageRating == null ? 0 : c.averageRating, c.enabled, spaceTypes);
        }
    }

    public record SpaceInput(UUID complexId, @Size(min = 1) String name, String description, @Size(min = 1) String spaceType,
                             @Positive Double price, @Pattern(regexp = "Disponible|Mantenimiento") String status,
                             @Positive Integer capacity, String floorType, String infrastructure, List<String> photos) {}

    public record SpaceResponse(UUID id, UUID complexId, String name, String description, String spaceType, double price,
                                String status, Integer capacity, String floorType, String infrastructure, List<String> photos) {
        public static SpaceResponse of(Space s) {
            return new SpaceResponse(s.id, s.complex.id, s.name, s.description, s.spaceType, s.price, s.status,
                    s.capacity, s.floorType, s.infrastructure, s.photos == null ? List.of() : s.photos);
        }
    }

    public record ClientInput(@NotBlank String firstName, String lastName, @NotBlank String phone, @Email String email) {}
    public record ClientResponse(UUID id, String firstName, String lastName, String phone, String email) {
        public static ClientResponse of(ComplexClient c) {
            return new ClientResponse(c.id, c.firstName, c.lastName, c.phone, c.email);
        }
    }
}
