package com.rentnow.api.service;

import com.rentnow.api.dto.BookingDto;
import com.rentnow.api.model.*;
import com.rentnow.api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookingStatusHistoryRepository historyRepository;
    private final ComplexRepository complexRepository;
    private final SpaceRepository spaceRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    public BookingService(
            BookingRepository bookingRepository,
            BookingStatusHistoryRepository historyRepository,
            ComplexRepository complexRepository,
            SpaceRepository spaceRepository,
            UserRepository userRepository,
            NotificationRepository notificationRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.historyRepository = historyRepository;
        this.complexRepository = complexRepository;
        this.spaceRepository = spaceRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
    }

    public List<Booking> getBookingsByClient(UUID clientId) {
        return bookingRepository.findByClientIdOrderByStartTimeDesc(clientId);
    }

    public List<Booking> getBookingsByComplex(UUID complexId) {
        return bookingRepository.findByComplexIdOrderByStartTimeDesc(complexId);
    }

    public List<Booking> getBookingsByComplexAndDate(UUID complexId, LocalDate date) {
        return bookingRepository.findByComplexIdAndBookingDateOrderByStartTimeAsc(complexId, date);
    }

    public Optional<Booking> getBookingById(UUID id) {
        return bookingRepository.findById(id);
    }

    @Transactional
    public Booking createBooking(BookingDto.CreateBookingRequest request) {
        Complex complex = complexRepository.findById(request.getComplexId())
                .orElseThrow(() -> new IllegalArgumentException("Complex not found: " + request.getComplexId()));

        Space space = spaceRepository.findById(request.getSpaceId())
                .orElseThrow(() -> new IllegalArgumentException("Space not found: " + request.getSpaceId()));

        User client = null;
        if (request.getClientId() != null) {
            client = userRepository.findById(request.getClientId()).orElse(null);
        }

        LocalDate bookingDate = request.getBookingDate() != null ? request.getBookingDate() : request.getStartTime().toLocalDate();

        // Check for collisions to prevent double booking
        List<Booking> collisions = bookingRepository.findCollidingBookings(
                space.getId(),
                bookingDate,
                request.getStartTime(),
                request.getEndTime()
        );

        if (!collisions.isEmpty()) {
            throw new IllegalStateException("Selected time slot is already booked for this space");
        }

        Booking booking = new Booking();
        booking.setComplex(complex);
        booking.setSpace(space);
        booking.setClient(client);
        booking.setClientName(request.getClientName() != null ? request.getClientName() : (client != null ? client.getFirstName() + " " + client.getLastName() : ""));
        booking.setClientPhone(request.getClientPhone() != null ? request.getClientPhone() : (client != null ? client.getPhone() : ""));
        booking.setClientEmail(request.getClientEmail() != null ? request.getClientEmail() : (client != null ? client.getEmail() : ""));
        booking.setStartTime(request.getStartTime());
        booking.setEndTime(request.getEndTime());
        booking.setBookingDate(bookingDate);
        booking.setDurationHours(request.getDurationHours() != null ? request.getDurationHours() : 1);
        booking.setAmount(request.getAmount() != null ? request.getAmount() : space.getPrice());
        booking.setIsPaid(false);
        booking.setCurrentStatus("CREADA");
        booking.setIsReviewed(false);
        booking.setIsAppBooking(request.getIsAppBooking() != null ? request.getIsAppBooking() : true);

        Booking savedBooking = bookingRepository.save(booking);

        // Record initial status in history
        BookingStatusHistory history = new BookingStatusHistory(savedBooking, "CREADA", "Reserva creada");
        historyRepository.save(history);

        // Notify complex owners
        for (User owner : complex.getOwners()) {
            Notification notification = new Notification();
            notification.setUser(owner);
            notification.setComplex(complex);
            notification.setBooking(savedBooking);
            notification.setType("NUEVA_RESERVA");
            notification.setTitle("Nueva Reserva Recibida");
            notification.setMessage("Nueva reserva para " + space.getName() + " el " + bookingDate);
            notification.setSpaceName(space.getName());
            notification.setStartTime(savedBooking.getStartTime());
            notification.setEndTime(savedBooking.getEndTime());
            notification.setIsRead(false);
            notificationRepository.save(notification);
        }

        return savedBooking;
    }

    @Transactional
    public Booking updateBookingStatus(UUID bookingId, String newStatus, String reason) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        booking.setCurrentStatus(newStatus);
        Booking updatedBooking = bookingRepository.save(booking);

        // Record status change in history
        BookingStatusHistory history = new BookingStatusHistory(updatedBooking, newStatus, reason);
        historyRepository.save(history);

        // Notify client user if present
        if (booking.getClient() != null) {
            String notificationType = switch (newStatus) {
                case "CONFIRMADA" -> "RESERVA_CONFIRMADA";
                case "CANCELADA" -> "RESERVA_CANCELADA";
                case "FINALIZADA" -> "RESERVA_FINALIZADA";
                default -> "ESTADO_RESERVA";
            };

            String message = switch (newStatus) {
                case "CONFIRMADA" -> "Tu reserva en " + booking.getComplex().getName() + " ha sido confirmada.";
                case "CANCELADA" -> "Tu reserva fue cancelada. " + (reason != null ? reason : "");
                case "FINALIZADA" -> "Tu reserva ha finalizado. ¡Esperamos que hayas disfrutado!";
                default -> "El estado de tu reserva cambió a " + newStatus;
            };

            Notification notification = new Notification();
            notification.setUser(booking.getClient());
            notification.setComplex(booking.getComplex());
            notification.setBooking(booking);
            notification.setType(notificationType);
            notification.setTitle("Reserva " + newStatus);
            notification.setMessage(message);
            notification.setSpaceName(booking.getSpace().getName());
            notification.setStartTime(booking.getStartTime());
            notification.setEndTime(booking.getEndTime());
            notification.setIsRead(false);
            notificationRepository.save(notification);
        }

        return updatedBooking;
    }
}
