package com.rentnow.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity @Table(name = "notifications")
public class Notification {
    @Id public UUID id = UUID.randomUUID();
    @ManyToOne @JoinColumn(name = "user_id") public User user;
    @ManyToOne @JoinColumn(name = "complex_id") public Complex complex;
    @ManyToOne @JoinColumn(name = "booking_id") public Booking booking;
    @Column(nullable = false) public String type;
    public String title;
    @Column(columnDefinition = "TEXT") public String message;
    @Column(name = "space_name") public String spaceName;
    @Column(name = "start_time") public LocalDateTime startTime;
    @Column(name = "end_time") public LocalDateTime endTime;
    @Column(name = "is_read") public boolean read;
    @Column(name = "created_at", updatable = false) public LocalDateTime createdAt = LocalDateTime.now();
}
