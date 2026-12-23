package com.rentnow.api.dto;

import com.rentnow.api.model.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public final class BookingDtos {
    /** Los datos del cliente solo se usan en reservas de mostrador (dueño o administrador). */
    public record Create(@NotNull UUID spaceId, UUID complexId, @NotNull LocalDateTime startTime, @NotNull Integer durationMinutes,
                         UUID complexClientId, String clientName, String clientPhone, @Email String clientEmail) {}
    public record Series(@NotNull @jakarta.validation.Valid Create booking, @NotNull LocalDate until) {}
    public record StatusUpdate(@NotNull BookingStatus status, @Size(max = 500) String reason) {}
    public record Payment(@NotNull Boolean paid) {}
    public record HistoryEntry(BookingStatus status, String reason, LocalDateTime date) {}

    public record Response(UUID id, UUID complexId, String complexName, UUID spaceId, String spaceName, String spaceType,
                           UUID clientId, String clientName, String clientPhone, String clientEmail,
                           LocalDateTime startTime, LocalDateTime endTime, LocalDate bookingDate, int durationMinutes,
                           double amount, boolean paid, BookingStatus status, boolean reviewed, boolean appBooking,
                           UUID seriesId, LocalDateTime cancellableUntil, List<HistoryEntry> history) {}

    public record Slot(LocalDateTime startTime, LocalDateTime endTime, List<UUID> availableSpaceIds) {}
}
