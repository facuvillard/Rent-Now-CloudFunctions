package com.rentnow.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity @Table(name = "bookings")
public class Booking {
    @Id public UUID id = UUID.randomUUID();
    @ManyToOne(optional = false) @JoinColumn(name = "complex_id") public Complex complex;
    @ManyToOne(optional = false) @JoinColumn(name = "space_id") public Space space;
    @ManyToOne @JoinColumn(name = "client_id") public User client;
    @Column(name = "client_name") public String clientName;
    @Column(name = "client_phone") public String clientPhone;
    @Column(name = "client_email") public String clientEmail;
    @Column(name = "start_time", nullable = false) public LocalDateTime startTime;
    @Column(name = "end_time", nullable = false) public LocalDateTime endTime;
    /** Día comercial: un turno de las 00:30 pertenece al día anterior. */
    @Column(name = "booking_date", nullable = false) public LocalDate bookingDate;
    @Column(name = "duration_minutes", nullable = false) public int durationMinutes;
    @Column(nullable = false) public Double amount;
    @Column(name = "is_paid") public boolean paid;
    @Enumerated(EnumType.STRING) @Column(name = "current_status", nullable = false) public BookingStatus status;
    @Column(name = "is_reviewed") public boolean reviewed;
    @Column(name = "is_app_booking") public boolean appBooking;
    @Column(name = "series_id") public UUID seriesId;
    @Column(name = "created_at", updatable = false) public LocalDateTime createdAt = LocalDateTime.now();
    @Column(name = "updated_at") public LocalDateTime updatedAt = LocalDateTime.now();
    @PreUpdate void touch() { updatedAt = LocalDateTime.now(); }
}
