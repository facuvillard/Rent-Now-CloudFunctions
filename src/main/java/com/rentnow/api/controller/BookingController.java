package com.rentnow.api.controller;

import com.rentnow.api.dto.BookingDto;
import com.rentnow.api.model.Booking;
import com.rentnow.api.model.User;
import com.rentnow.api.service.BookingService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody BookingDto.CreateBookingRequest request, Authentication authentication) {
        try {
            if (request.getClientId() == null && authentication != null && authentication.getPrincipal() instanceof User user) {
                request.setClientId(user.getId());
                request.setClientName(user.getFirstName() + " " + user.getLastName());
                request.setClientPhone(user.getPhone());
                request.setClientEmail(user.getEmail());
            }
            Booking booking = bookingService.createBooking(request);
            return ResponseEntity.ok(booking);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("status", "ERROR", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("status", "ERROR", "message", e.getMessage()));
        }
    }

    @GetMapping("/my-bookings")
    public ResponseEntity<?> getMyBookings(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof User user)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        return ResponseEntity.ok(bookingService.getBookingsByClient(user.getId()));
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<Booking>> getByClient(@PathVariable UUID clientId) {
        return ResponseEntity.ok(bookingService.getBookingsByClient(clientId));
    }

    @GetMapping("/complex/{complexId}")
    public ResponseEntity<List<Booking>> getByComplex(@PathVariable UUID complexId) {
        return ResponseEntity.ok(bookingService.getBookingsByComplex(complexId));
    }

    @GetMapping("/complex/{complexId}/date")
    public ResponseEntity<List<Booking>> getByComplexAndDate(
            @PathVariable UUID complexId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(bookingService.getBookingsByComplexAndDate(complexId, date));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable UUID id) {
        return bookingService.getBookingById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable UUID id, @RequestBody BookingDto.UpdateStatusRequest request) {
        try {
            Booking updated = bookingService.updateBookingStatus(id, request.getStatus(), request.getReason());
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
