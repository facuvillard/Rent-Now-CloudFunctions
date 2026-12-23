package com.rentnow.api.security;

import java.util.UUID;

public record AuthUser(UUID id, String role) {
    public boolean isAdmin() { return "ADMIN".equals(role); }
    public boolean isClient() { return "CLIENT".equals(role); }
}
