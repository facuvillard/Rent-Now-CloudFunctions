package com.rentnow.api.controller;

import com.rentnow.api.dto.ReviewDto;
import com.rentnow.api.model.Review;
import com.rentnow.api.model.User;
import com.rentnow.api.service.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/complex/{complexId}")
    public ResponseEntity<List<Review>> getByComplex(@PathVariable UUID complexId) {
        return ResponseEntity.ok(reviewService.getReviewsByComplex(complexId));
    }

    @PostMapping
    public ResponseEntity<?> createReview(@RequestBody ReviewDto.CreateReviewRequest request, Authentication authentication) {
        try {
            if (request.getClientId() == null && authentication != null && authentication.getPrincipal() instanceof User user) {
                request.setClientId(user.getId());
                request.setClientName(user.getFirstName() + " " + user.getLastName());
            }
            Review review = reviewService.createReview(request);
            return ResponseEntity.ok(review);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("status", "ERROR", "message", e.getMessage()));
        }
    }
}
