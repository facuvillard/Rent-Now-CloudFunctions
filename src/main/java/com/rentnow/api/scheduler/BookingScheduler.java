package com.rentnow.api.scheduler;

import com.rentnow.api.model.Booking;
import com.rentnow.api.repository.BookingRepository;
import com.rentnow.api.service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class BookingScheduler {

    private static final Logger log = LoggerFactory.getLogger(BookingScheduler.class);

    private final BookingRepository bookingRepository;
    private final BookingService bookingService;

    public BookingScheduler(BookingRepository bookingRepository, BookingService bookingService) {
        this.bookingRepository = bookingRepository;
        this.bookingService = bookingService;
    }

    /**
     * Runs every 10 minutes to transition booking states automatically.
     * Replaces Firebase updateReservasState and updateReservasStateWhenStateIsCreate.
     */
    @Scheduled(cron = "0 */10 * * * *")
    public void updateBookingStates() {
        LocalDateTime now = LocalDateTime.now();
        log.info("Running automatic booking state transition job at {}", now);

        // 1. Move CONFIRMADA to EN_HORARIO / EN_CURSO
        List<Booking> confirmedBookings = bookingRepository.findByCurrentStatus("CONFIRMADA");
        for (Booking booking : confirmedBookings) {
            if (now.isAfter(booking.getStartTime()) && now.isBefore(booking.getEndTime())) {
                log.info("Moving booking {} to EN_HORARIO", booking.getId());
                bookingService.updateBookingStatus(booking.getId(), "EN_HORARIO", "El turno ha comenzado.");
            }
        }

        // 2. Move EN_HORARIO or EN_CURSO to FINALIZADA
        List<Booking> onScheduleBookings = bookingRepository.findByCurrentStatus("EN_HORARIO");
        onScheduleBookings.addAll(bookingRepository.findByCurrentStatus("EN_CURSO"));
        for (Booking booking : onScheduleBookings) {
            if (now.isAfter(booking.getEndTime())) {
                log.info("Moving booking {} to FINALIZADA", booking.getId());
                bookingService.updateBookingStatus(booking.getId(), "FINALIZADA", "El turno ha finalizado.");
            }
        }

        // 3. Auto-cancel CREADA bookings if not confirmed in time
        List<Booking> createdBookings = bookingRepository.findByCurrentStatus("CREADA");
        for (Booking booking : createdBookings) {
            if (now.isAfter(booking.getStartTime().minusHours(1))) {
                log.info("Auto-cancelling unconfirmed booking {}", booking.getId());
                bookingService.updateBookingStatus(booking.getId(), "CANCELADA", "La reserva no fue confirmada a tiempo.");
            }
        }
    }
}
