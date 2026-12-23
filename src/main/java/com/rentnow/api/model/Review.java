package com.rentnow.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity @Table(name = "reviews")
public class Review {
    @Id public UUID id = UUID.randomUUID();
    @ManyToOne(optional = false) @JoinColumn(name = "complex_id") public Complex complex;
    @ManyToOne @JoinColumn(name = "booking_id") public Booking booking;
    @ManyToOne @JoinColumn(name = "client_id") public User client;
    @Column(name = "client_name") public String clientName;
    @Column(nullable = false) public int score;
    @Column(columnDefinition = "TEXT") public String comment;
    @Column(name = "created_at", updatable = false) public LocalDateTime createdAt = LocalDateTime.now();
}
