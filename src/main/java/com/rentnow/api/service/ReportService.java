package com.rentnow.api.service;

import com.rentnow.api.dto.OtherDtos.*;
import com.rentnow.api.error.ApiException;
import com.rentnow.api.model.*;
import com.rentnow.api.repository.*;
import com.rentnow.api.security.AuthUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReportService {
    private final BookingRepository bookings;
    private final SpaceRepository spaces;
    private final ComplexRepository complexes;
    private final Access access;

    ReportService(BookingRepository bookings, SpaceRepository spaces, ComplexRepository complexes, Access access) {
        this.bookings = bookings;
        this.spaces = spaces;
        this.complexes = complexes;
        this.access = access;
    }

    private static boolean completed(Booking b) { return b.status == BookingStatus.FINALIZADA; }
    private static boolean unfulfilled(Booking b) {
        return b.status == BookingStatus.CANCELADA || b.status == BookingStatus.SIN_CONCURRENCIA;
    }

    public Dashboard dashboard(UUID complexId, LocalDate date, AuthUser user) {
        access.managed(user, complexId);
        List<Booking> day = bookings.findByComplexIdAndBookingDateBetweenOrderByStartTime(complexId, date, date);
        List<Booking> closed = day.stream().filter(b -> completed(b) || unfulfilled(b)).toList();
        List<SpaceStats> perSpace = spaces.findByComplexIdAndEnabledTrueOrderByName(complexId).stream().map(s -> new SpaceStats(
                s.id, s.name,
                closed.stream().filter(b -> b.space.id.equals(s.id) && completed(b)).count(),
                closed.stream().filter(b -> b.space.id.equals(s.id) && unfulfilled(b)).count())).toList();
        return new Dashboard(closed.stream().filter(ReportService::completed).count(),
                closed.stream().filter(ReportService::unfulfilled).count(),
                closed.stream().filter(b -> b.appBooking).count(),
                closed.stream().filter(b -> !b.appBooking).count(), perSpace);
    }

    public Occupancy occupancy(UUID complexId, LocalDate from, LocalDate to, AuthUser user) {
        access.managed(user, complexId);
        if (to.isBefore(from)) throw ApiException.badRequest("El rango de fechas es inválido");
        record Key(DayOfWeek day, int hour, UUID spaceId) {}
        Map<Key, Long> counts = bookings.findByComplexIdAndBookingDateBetweenOrderByStartTime(complexId, from, to).stream()
                .filter(b -> !unfulfilled(b))
                .collect(Collectors.groupingBy(b -> new Key(b.bookingDate.getDayOfWeek(), b.startTime.getHour(), b.space.id),
                        LinkedHashMap::new, Collectors.counting()));
        return new Occupancy(counts.values().stream().mapToLong(Long::longValue).sum(), counts.entrySet().stream()
                .map(e -> new OccupancyCell(e.getKey().day(), e.getKey().hour(), e.getKey().spaceId(), e.getValue())).toList());
    }

    public List<RankingEntry> ranking(LocalDate date) {
        Map<UUID, Long> counts = bookings.findByBookingDate(date).stream()
                .collect(Collectors.groupingBy(b -> b.complex.id, Collectors.counting()));
        return complexes.findByDeletedAtIsNullOrderByName().stream()
                .map(c -> new RankingEntry(c.id, c.name, counts.getOrDefault(c.id, 0L)))
                .sorted(Comparator.comparingLong(RankingEntry::bookings).reversed())
                .toList();
    }
}
