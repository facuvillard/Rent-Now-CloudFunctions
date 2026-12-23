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
class FeedbackController {
    private final FeedbackService feedback;

    FeedbackController(FeedbackService feedback) { this.feedback = feedback; }

    @GetMapping("/reviews/complex/{complexId}") List<OtherDtos.ReviewResponse> reviews(@PathVariable UUID complexId) { return feedback.reviewsOf(complexId); }

    @PostMapping("/reviews")
    OtherDtos.ReviewResponse review(@Valid @RequestBody OtherDtos.ReviewInput body, @AuthenticationPrincipal AuthUser user) {
        return feedback.review(body, user);
    }

    @GetMapping("/notifications")
    List<OtherDtos.NotificationResponse> notifications(@RequestParam(defaultValue = "false") boolean unreadOnly,
                                                      @AuthenticationPrincipal AuthUser user) {
        return feedback.notifications(user, unreadOnly);
    }

    @PatchMapping("/notifications/{id}/read") @ResponseStatus(HttpStatus.NO_CONTENT)
    void read(@PathVariable UUID id, @AuthenticationPrincipal AuthUser user) { feedback.markRead(id, user); }

    @PostMapping("/notifications/mark-all-read") @ResponseStatus(HttpStatus.NO_CONTENT)
    void readAll(@AuthenticationPrincipal AuthUser user) { feedback.markAllRead(user); }
}
