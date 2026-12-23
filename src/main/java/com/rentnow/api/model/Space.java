package com.rentnow.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity @Table(name = "spaces")
public class Space {
    @Id public UUID id = UUID.randomUUID();
    @ManyToOne(optional = false) @JoinColumn(name = "complex_id") public Complex complex;
    @Column(nullable = false) public String name;
    @Column(name = "space_type", nullable = false) public String spaceType;
    @Column(nullable = false) public Double price;
    @Column(name = "turn_minutes", nullable = false) public int turnMinutes = 60;
    public String status = "Disponible";
    @Convert(converter = JsonConverters.Strings.class) @Column(columnDefinition = "TEXT") public List<String> photos;
    @Column(name = "is_enabled") public boolean enabled = true;
    @Column(name = "created_at", updatable = false) public LocalDateTime createdAt = LocalDateTime.now();
}
