package com.rentnow.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity @Table(name = "users")
public class User {
    @Id public UUID id = UUID.randomUUID();
    @Column(nullable = false, unique = true) public String email;
    @Column(name = "password_hash") public String passwordHash;
    @Column(name = "first_name") public String firstName;
    @Column(name = "last_name") public String lastName;
    @Column(nullable = false) public String role = "CLIENT";
    public String phone;
    public String province;
    public String city;
    public String address;
    @Column(name = "birth_date") public String birthDate;
    @Column(name = "is_enabled") public boolean enabled = true;
    @Column(name = "created_at", updatable = false) public LocalDateTime createdAt = LocalDateTime.now();
    @Column(name = "updated_at") public LocalDateTime updatedAt = LocalDateTime.now();
    @PreUpdate void touch() { updatedAt = LocalDateTime.now(); }
}
