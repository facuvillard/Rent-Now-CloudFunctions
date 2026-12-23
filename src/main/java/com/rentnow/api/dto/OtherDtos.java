package com.rentnow.api.dto;

import com.rentnow.api.model.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public final class OtherDtos {
    public record ReviewInput(@NotNull UUID bookingId, @NotNull @Min(1) @Max(5) Integer score, @Size(max = 1000) String comment) {}
    public record ReviewResponse(UUID id, UUID complexId, String clientName, int score, String comment, LocalDateTime createdAt) {
        public static ReviewResponse of(Review r) {
            return new ReviewResponse(r.id, r.complex.id, r.clientName, r.score, r.comment, r.createdAt);
        }
    }
    public record NotificationResponse(UUID id, String type, String title, String message, UUID complexId, UUID bookingId,
                                       String spaceName, LocalDateTime startTime, LocalDateTime endTime, boolean read,
                                       LocalDateTime createdAt) {
        public static NotificationResponse of(Notification n) {
            return new NotificationResponse(n.id, n.type, n.title, n.message, n.complex == null ? null : n.complex.id,
                    n.booking == null ? null : n.booking.id, n.spaceName, n.startTime, n.endTime, n.read, n.createdAt);
        }
    }
    public record Contact(@NotBlank @Size(max = 100) String name, @NotBlank @Email String email, @Size(max = 50) String phone,
                          @NotBlank @Size(max = 150) String subject, @NotBlank @Size(max = 2000) String message) {}
    public record Help(@NotBlank @Size(max = 150) String subject, @NotBlank @Size(max = 2000) String message) {}
    public record DeletionRequest(@NotBlank @Size(max = 1000) String reason) {}
    public record Media(String url) {}
    public record Message(String message) {}

    public record SpaceStats(UUID spaceId, String spaceName, long completed, long unfulfilled) {}
    public record Dashboard(long completed, long unfulfilled, long appBookings, long counterBookings, List<SpaceStats> spaces) {}
    public record OccupancyCell(DayOfWeek day, int hour, UUID spaceId, long bookings) {}
    public record Occupancy(long total, List<OccupancyCell> cells) {}
    public record RankingEntry(UUID complexId, String complexName, long bookings) {}
}
