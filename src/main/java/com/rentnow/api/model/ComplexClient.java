package com.rentnow.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity @Table(name = "complex_clients")
public class ComplexClient {
    @Id public UUID id = UUID.randomUUID();
    @ManyToOne(optional = false) @JoinColumn(name = "complex_id") public Complex complex;
    @Column(name = "first_name", nullable = false) public String firstName;
    @Column(name = "last_name") public String lastName;
    @Column(nullable = false) public String phone;
    public String email;
}
