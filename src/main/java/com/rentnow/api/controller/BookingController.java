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
@RequestMapping("/api/bookings")
class BookingController {
    private final BookingService bookings;

    BookingController(BookingService bookings) { this.bookings = bookings; }

    @PostMapping
    BookingDtos.Response create(@Valid @RequestBody BookingDtos.Create body, @AuthenticationPrincipal AuthUser user) {
        return bookings.create(body, user);
    }

    @PostMapping("/series")
    List<BookingDtos.Response> series(@Valid @RequestBody BookingDtos.Series body, @AuthenticationPrincipal AuthUser user) {
        return bookings.createSeries(body, user);
    }

    @GetMapping("/my-bookings") List<BookingDtos.Response> mine(@AuthenticationPrincipal AuthUser user) { return bookings.mine(user); }

    @GetMapping("/complex/{complexId}")
    List<BookingDtos.Response> byComplex(@PathVariable UUID complexId,
                                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                        @RequestParam(required = false) BookingStatus status,
                                        @RequestParam(required = false) UUID spaceId,
                                        @AuthenticationPrincipal AuthUser user) {
        return bookings.ofComplex(complexId, from, to, status, spaceId, user);
    }

    @GetMapping("/{id}") BookingDtos.Response get(@PathVariable UUID id, @AuthenticationPrincipal AuthUser user) { return bookings.get(id, user); }

    @PatchMapping("/{id}/status")
    BookingDtos.Response status(@PathVariable UUID id, @Valid @RequestBody BookingDtos.StatusUpdate body,
                               @AuthenticationPrincipal AuthUser user) {
        return bookings.updateStatus(id, body, user);
    }

    @PatchMapping("/{id}/payment")
    BookingDtos.Response payment(@PathVariable UUID id, @Valid @RequestBody BookingDtos.Payment body,
                                @AuthenticationPrincipal AuthUser user) {
        return bookings.setPaid(id, body.paid(), user);
    }
}
