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
@RequestMapping("/api")
class ComplexController {
    private final VenueService venues;

    ComplexController(VenueService venues) { this.venues = venues; }

    @GetMapping("/complexes")
    List<VenueDtos.ComplexResponse> search(@RequestParam(required = false) String province,
                                          @RequestParam(required = false) String city,
                                          @RequestParam(required = false) String spaceType) {
        return venues.search(province, city, spaceType);
    }

    @GetMapping("/complexes/nearby")
    List<VenueDtos.ComplexResponse> nearby(@RequestParam double lat, @RequestParam double lng,
                                          @RequestParam(defaultValue = "25000") double radius) {
        return venues.nearby(lat, lng, radius);
    }

    @GetMapping("/complexes/my-complexes") List<VenueDtos.ComplexResponse> mine(@AuthenticationPrincipal AuthUser user) { return venues.mine(user); }
    @GetMapping("/admin/complexes") List<VenueDtos.ComplexResponse> all() { return venues.all(); }
    @GetMapping("/complexes/{id}") VenueDtos.ComplexResponse get(@PathVariable UUID id, @AuthenticationPrincipal AuthUser user) { return venues.get(id, user); }

    @PostMapping("/complexes")
    VenueDtos.ComplexResponse create(@Valid @RequestBody VenueDtos.ComplexInput body, @AuthenticationPrincipal AuthUser user) {
        return venues.create(body, user);
    }

    @PatchMapping("/complexes/{id}")
    VenueDtos.ComplexResponse update(@PathVariable UUID id, @Valid @RequestBody VenueDtos.ComplexInput body,
                                    @AuthenticationPrincipal AuthUser user) {
        return venues.update(id, body, user);
    }

    @PatchMapping("/complexes/{id}/enabled")
    VenueDtos.ComplexResponse enabled(@PathVariable UUID id, @Valid @RequestBody AuthDtos.Enabled body) {
        return venues.setEnabled(id, body.enabled());
    }

    @DeleteMapping("/complexes/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID id, @AuthenticationPrincipal AuthUser user) { venues.delete(id, user); }

    @PostMapping("/complexes/{id}/deletion-request") @ResponseStatus(HttpStatus.ACCEPTED)
    void requestDeletion(@PathVariable UUID id, @Valid @RequestBody OtherDtos.DeletionRequest body,
                         @AuthenticationPrincipal AuthUser user) {
        venues.requestDeletion(id, body.reason(), user);
    }

    @GetMapping("/complexes/{id}/clients")
    List<VenueDtos.ClientResponse> clients(@PathVariable UUID id, @RequestParam(required = false) String phone,
                                          @AuthenticationPrincipal AuthUser user) {
        return venues.clients(id, phone, user);
    }

    @PostMapping("/complexes/{id}/clients")
    VenueDtos.ClientResponse addClient(@PathVariable UUID id, @Valid @RequestBody VenueDtos.ClientInput body,
                                      @AuthenticationPrincipal AuthUser user) {
        return venues.addClient(id, body, user);
    }
}
