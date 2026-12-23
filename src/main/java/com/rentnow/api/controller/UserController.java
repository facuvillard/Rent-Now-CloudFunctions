package com.rentnow.api.controller;

import com.rentnow.api.dto.*;
import com.rentnow.api.model.BookingStatus;
import com.rentnow.api.security.AuthUser;
import com.rentnow.api.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
class UserController {
    private final UserService users;

    UserController(UserService users) { this.users = users; }

    @GetMapping List<AuthDtos.UserResponse> all() { return users.all(); }
    @GetMapping("/{id}") AuthDtos.UserResponse get(@PathVariable UUID id) { return users.get(id); }
    @PostMapping AuthDtos.UserResponse create(@Valid @RequestBody AuthDtos.AdminUser body) { return users.create(body); }
    @PutMapping("/{id}") AuthDtos.UserResponse update(@PathVariable UUID id, @Valid @RequestBody AuthDtos.AdminUser body) { return users.update(id, body); }
    @PatchMapping("/{id}/enabled") AuthDtos.UserResponse enabled(@PathVariable UUID id, @Valid @RequestBody AuthDtos.Enabled body) { return users.setEnabled(id, body.enabled()); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void delete(@PathVariable UUID id) { users.delete(id); }
}
