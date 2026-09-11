package com.rentnow.api.service;

import com.rentnow.api.dto.ReviewDto;
import com.rentnow.api.model.Booking;
import com.rentnow.api.model.Complex;
import com.rentnow.api.model.Review;
import com.rentnow.api.model.User;
import com.rentnow.api.repository.BookingRepository;
import com.rentnow.api.repository.ComplexRepository;
import com.rentnow.api.repository.ReviewRepository;
import com.rentnow.api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ComplexRepository complexRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            ComplexRepository complexRepository,
            BookingRepository bookingRepository,
            UserRepository userRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.complexRepository = complexRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    public List<Review> getReviewsByComplex(UUID complexId) {
        return reviewRepository.findByComplexIdOrderByCreatedAtDesc(complexId);
    }

    @Transactional
    public Review createReview(ReviewDto.CreateReviewRequest request) {
        Complex complex = complexRepository.findById(request.getComplexId())
                .orElseThrow(() -> new IllegalArgumentException("Complex not found: " + request.getComplexId()));

        Booking booking = null;
        if (request.getBookingId() != null) {
            booking = bookingRepository.findById(request.getBookingId()).orElse(null);
        }

        User client = null;
        if (request.getClientId() != null) {
            client = userRepository.findById(request.getClientId()).orElse(null);
        }

        Review review = new Review();
        review.setComplex(complex);
        review.setBooking(booking);
        review.setClient(client);
        review.setClientName(request.getClientName() != null ? request.getClientName() : (client != null ? client.getFirstName() + " " + client.getLastName() : "Deportista"));
        review.setScore(request.getScore() != null ? request.getScore() : 5);
        review.setComment(request.getComment());

        Review savedReview = reviewRepository.save(review);

        // Recalculate average rating
        Double avgRating = reviewRepository.calculateAverageRatingByComplexId(complex.getId());
        if (avgRating != null) {
            complex.setAverageRating(Math.round(avgRating * 10.0) / 10.0);
            complexRepository.save(complex);
        }

        // Mark booking as reviewed
        if (booking != null) {
            booking.setIsReviewed(true);
            bookingRepository.save(booking);
        }

        return savedReview;
    }
}
