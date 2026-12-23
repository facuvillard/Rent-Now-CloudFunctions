package com.rentnow.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity @Table(name = "password_reset_tokens")
public class PasswordResetToken {
    @Id @Column(name = "token_hash") public String tokenHash;
    @ManyToOne(optional = false) @JoinColumn(name = "user_id") public User user;
    @Column(name = "expires_at", nullable = false) public LocalDateTime expiresAt;
    @Column(name = "used_at") public LocalDateTime usedAt;
}
