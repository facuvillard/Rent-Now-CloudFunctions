package com.rentnow.api.repository;

import com.rentnow.api.model.*;
import java.time.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, UUID> {
    List<Booking> findByClientIdOrderByStartTimeDesc(UUID clientId);
    List<Booking> findByComplexIdAndBookingDateBetweenOrderByStartTime(UUID complexId, LocalDate from, LocalDate to);
    List<Booking> findByBookingDate(LocalDate date);
    List<Booking> findByStatusAndStartTimeLessThanEqual(BookingStatus status, LocalDateTime limit);
    List<Booking> findByStatusAndEndTimeLessThanEqual(BookingStatus status, LocalDateTime limit);

    @Query("""
        select b from Booking b where b.space.id in :spaceIds and b.status <> com.rentnow.api.model.BookingStatus.CANCELADA
        and b.startTime < :end and b.endTime > :start""")
    List<Booking> findOverlapping(@Param("spaceIds") Collection<UUID> spaceIds,
                                  @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
