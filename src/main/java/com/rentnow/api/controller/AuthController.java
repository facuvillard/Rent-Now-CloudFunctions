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
@RequestMapping("/api/auth")
class AuthController {
    private final AuthService auth;
    private final UserService users;
    private final RateLimiter limiter;

    AuthController(AuthService auth, UserService users, RateLimiter limiter) {
        this.auth = auth;
        this.users = users;
        this.limiter = limiter;
    }

    @PostMapping("/register") AuthDtos.Session register(@Valid @RequestBody AuthDtos.Register body) { return auth.register(body); }
    @PostMapping("/login") AuthDtos.Session login(@Valid @RequestBody AuthDtos.Login body) { return auth.login(body); }
    @PostMapping("/google") AuthDtos.Session google(@Valid @RequestBody AuthDtos.Google body) { return auth.google(body); }

    @PostMapping("/password/forgot")
    OtherDtos.Message forgot(@Valid @RequestBody AuthDtos.Forgot body, HttpServletRequest request) {
        limiter.check("forgot:" + request.getRemoteAddr());
        auth.forgotPassword(body.email());
        return new OtherDtos.Message("Si el email está registrado, vas a recibir un enlace");
    }

    @PostMapping("/password/reset")
    OtherDtos.Message reset(@Valid @RequestBody AuthDtos.Reset body) {
        auth.resetPassword(body);
        return new OtherDtos.Message("Contraseña actualizada");
    }

    @GetMapping("/me") AuthDtos.UserResponse me(@AuthenticationPrincipal AuthUser user) { return users.get(user.id()); }

    @PutMapping("/me")
    AuthDtos.UserResponse update(@Valid @RequestBody AuthDtos.ProfileUpdate body, @AuthenticationPrincipal AuthUser user) {
        return users.updateProfile(user.id(), body);
    }
}
