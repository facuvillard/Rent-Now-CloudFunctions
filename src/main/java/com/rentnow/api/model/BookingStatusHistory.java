package com.rentnow.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity @Table(name = "booking_status_history")
public class BookingStatusHistory {
    @Id public UUID id = UUID.randomUUID();
    @ManyToOne(optional = false) @JoinColumn(name = "booking_id") public Booking booking;
    @Enumerated(EnumType.STRING) @Column(nullable = false) public BookingStatus status;
    @Column(columnDefinition = "TEXT") public String reason;
    @Column(name = "created_at", updatable = false) public LocalDateTime createdAt;
}
