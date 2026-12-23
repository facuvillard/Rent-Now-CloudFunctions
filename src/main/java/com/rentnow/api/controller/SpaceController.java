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
@RequestMapping("/api/spaces")
class SpaceController {
    private final VenueService venues;
    private final BookingService bookings;

    SpaceController(VenueService venues, BookingService bookings) {
        this.venues = venues;
        this.bookings = bookings;
    }

    @GetMapping("/complex/{complexId}")
    List<VenueDtos.SpaceResponse> byComplex(@PathVariable UUID complexId, @AuthenticationPrincipal AuthUser user) {
        return venues.spacesOf(complexId, user);
    }

    @GetMapping("/complex/{complexId}/slots")
    List<BookingDtos.Slot> slots(@PathVariable UUID complexId, @RequestParam(required = false) String spaceType,
                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                 @RequestParam(defaultValue = "60") int durationMinutes) {
        return bookings.availability(complexId, spaceType, date, durationMinutes);
    }

    @GetMapping("/{id}") VenueDtos.SpaceResponse get(@PathVariable UUID id, @AuthenticationPrincipal AuthUser user) { return venues.getSpace(id, user); }

    @PostMapping
    VenueDtos.SpaceResponse create(@Valid @RequestBody VenueDtos.SpaceInput body, @AuthenticationPrincipal AuthUser user) {
        return venues.createSpace(body, user);
    }

    @PatchMapping("/{id}")
    VenueDtos.SpaceResponse update(@PathVariable UUID id, @Valid @RequestBody VenueDtos.SpaceInput body,
                                  @AuthenticationPrincipal AuthUser user) {
        return venues.updateSpace(id, body, user);
    }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID id, @AuthenticationPrincipal AuthUser user) { venues.deleteSpace(id, user); }
}
