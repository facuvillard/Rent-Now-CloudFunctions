package com.rentnow.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity @Table(name = "complexes")
public class Complex {
    @Id public UUID id = UUID.randomUUID();
    @Column(nullable = false) public String name;
    public String phone;
    public String email;
    public String province;
    public String city;
    public String neighborhood;
    public String street;
    public String number;
    public Double latitude;
    public Double longitude;
    public String instagram;
    public String facebook;
    public String twitter;
    @Convert(converter = JsonConverters.Strings.class) @Column(columnDefinition = "TEXT") public List<String> photos;
    @Convert(converter = JsonConverters.Schedules.class) @Column(columnDefinition = "TEXT") public Map<DayOfWeek, DaySchedule> schedules;
    @Convert(converter = JsonConverters.Parameters.class) @Column(name = "booking_parameters", columnDefinition = "TEXT") public BookingParameters bookingParameters;
    @Column(name = "average_rating") public Double averageRating = 0.0;
    @Column(name = "is_enabled") public boolean enabled = true;
    @Column(name = "deleted_at") public LocalDateTime deletedAt;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "complex_owners", joinColumns = @JoinColumn(name = "complex_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
    public Set<User> owners = new HashSet<>();
    @Column(name = "created_at", updatable = false) public LocalDateTime createdAt = LocalDateTime.now();
    @Column(name = "updated_at") public LocalDateTime updatedAt = LocalDateTime.now();
    @PreUpdate void touch() { updatedAt = LocalDateTime.now(); }
    public boolean isVisible() { return enabled && deletedAt == null; }
    public boolean isOwnedBy(UUID userId) { return owners.stream().anyMatch(o -> o.id.equals(userId)); }
}
