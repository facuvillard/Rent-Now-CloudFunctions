package com.rentnow.api.service;

import com.rentnow.api.dto.AuthDtos.*;
import com.rentnow.api.error.ApiException;
import com.rentnow.api.model.User;
import com.rentnow.api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional
public class UserService {
    private final UserRepository users;
    private final AuthService auth;

    UserService(UserRepository users, AuthService auth) {
        this.users = users;
        this.auth = auth;
    }

    private User find(UUID id) { return users.findById(id).orElseThrow(() -> ApiException.notFound("El usuario")); }

    public UserResponse get(UUID id) { return UserResponse.of(find(id)); }

    public List<UserResponse> all() {
        return users.findAll().stream().sorted(Comparator.comparing((User u) -> u.email)).map(UserResponse::of).toList();
    }

    public UserResponse updateProfile(UUID id, ProfileUpdate p) {
        User u = find(id);
        if (p.firstName() != null) u.firstName = p.firstName();
        if (p.lastName() != null) u.lastName = p.lastName();
        if (p.phone() != null) u.phone = p.phone();
        if (p.province() != null) u.province = p.province();
        if (p.city() != null) u.city = p.city();
        if (p.address() != null) u.address = p.address();
        if (p.birthDate() != null) u.birthDate = p.birthDate();
        return UserResponse.of(u);
    }

    /** Sin contraseña por defecto: la persona la define con el enlace que recibe. */
    public UserResponse create(AdminUser input) {
        String email = AuthService.normalize(input.email());
        if (users.findByEmailIgnoreCase(email).isPresent()) throw ApiException.conflict("El email ya está registrado");
        User u = new User();
        apply(u, input, email);
        users.save(u);
        auth.sendPasswordLink(u, "Te crearon una cuenta en Rent Now");
        return UserResponse.of(u);
    }

    public UserResponse update(UUID id, AdminUser input) {
        User u = find(id);
        String email = AuthService.normalize(input.email());
        users.findByEmailIgnoreCase(email).filter(other -> !other.id.equals(id))
                .ifPresent(other -> { throw ApiException.conflict("El email ya está registrado"); });
        apply(u, input, email);
        return UserResponse.of(u);
    }

    private void apply(User u, AdminUser input, String email) {
        u.email = email;
        u.firstName = input.firstName();
        u.lastName = input.lastName();
        u.role = input.role();
        u.phone = input.phone();
        u.province = input.province();
        u.city = input.city();
        u.address = input.address();
        u.birthDate = input.birthDate();
    }

    public UserResponse setEnabled(UUID id, boolean enabled) {
        User u = find(id);
        u.enabled = enabled;
        return UserResponse.of(u);
    }

    public void delete(UUID id) { users.delete(find(id)); }
}
