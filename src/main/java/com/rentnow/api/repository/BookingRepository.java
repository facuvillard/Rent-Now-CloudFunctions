package com.rentnow.api.repository;

import com.rentnow.api.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID> {

    List<Booking> findByClientIdOrderByStartTimeDesc(UUID clientId);

    List<Booking> findByComplexIdOrderByStartTimeDesc(UUID complexId);

    List<Booking> findByComplexIdAndBookingDateOrderByStartTimeAsc(UUID complexId, LocalDate bookingDate);

    List<Booking> findBySpaceIdAndBookingDate(UUID spaceId, LocalDate bookingDate);

    List<Booking> findByCurrentStatus(String currentStatus);

    @Query("""
        SELECT b FROM Booking b
        WHERE b.space.id = :spaceId
          AND b.bookingDate = :bookingDate
          AND b.currentStatus <> 'CANCELADA'
          AND b.startTime < :endTime
          AND b.endTime > :startTime
    """)
    List<Booking> findCollidingBookings(
        @Param("spaceId") UUID spaceId,
        @Param("bookingDate") LocalDate bookingDate,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
}
