package com.rentnow.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity @Table(name = "spaces")
public class Space {
    @Id public UUID id = UUID.randomUUID();
    @ManyToOne(optional = false) @JoinColumn(name = "complex_id") public Complex complex;
    @Column(nullable = false) public String name;
    @Column(columnDefinition = "TEXT") public String description;
    @Column(name = "space_type", nullable = false) public String spaceType;
    @Column(nullable = false) public Double price;
    public String status = "Disponible";
    @Convert(converter = JsonConverters.Strings.class) @Column(columnDefinition = "TEXT") public List<String> photos;
    public Integer capacity;
    @Column(name = "floor_type") public String floorType;
    public String infrastructure;
    @Column(name = "is_enabled") public boolean enabled = true;
    @Column(name = "created_at", updatable = false) public LocalDateTime createdAt = LocalDateTime.now();
}
