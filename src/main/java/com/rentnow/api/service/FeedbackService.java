package com.rentnow.api.service;

import com.rentnow.api.dto.OtherDtos.*;
import com.rentnow.api.error.ApiException;
import com.rentnow.api.model.*;
import com.rentnow.api.repository.*;
import com.rentnow.api.security.AuthUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

/** Valoraciones y notificaciones. */
@Service
@Transactional
public class FeedbackService {
    private final ReviewRepository reviews;
    private final BookingRepository bookings;
    private final NotificationRepository notifications;

    FeedbackService(ReviewRepository reviews, BookingRepository bookings, NotificationRepository notifications) {
        this.reviews = reviews;
        this.bookings = bookings;
        this.notifications = notifications;
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> reviewsOf(UUID complexId) {
        return reviews.findByComplexIdOrderByCreatedAtDesc(complexId).stream().map(ReviewResponse::of).toList();
    }

    public ReviewResponse review(ReviewInput input, AuthUser user) {
        Booking booking = bookings.findById(input.bookingId()).orElseThrow(() -> ApiException.notFound("La reserva"));
        if (booking.client == null || !booking.client.id.equals(user.id())) throw ApiException.forbidden();
        if (booking.status != BookingStatus.FINALIZADA) throw ApiException.conflict("Solo se valoran turnos finalizados");
        if (booking.reviewed || reviews.existsByBookingId(booking.id)) throw ApiException.conflict("La reserva ya fue valorada");
        Review review = new Review();
        review.complex = booking.complex;
        review.booking = booking;
        review.client = booking.client;
        review.clientName = booking.clientName;
        review.score = input.score();
        review.comment = input.comment();
        reviews.saveAndFlush(review);
        booking.reviewed = true;
        booking.complex.averageRating = Math.round(reviews.averageScore(booking.complex.id) * 10) / 10.0;
        return ReviewResponse.of(review);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> notifications(AuthUser user, boolean unreadOnly) {
        var list = unreadOnly ? notifications.findByUserIdAndReadFalseOrderByCreatedAtDesc(user.id())
                : notifications.findByUserIdOrderByCreatedAtDesc(user.id());
        return list.stream().map(NotificationResponse::of).toList();
    }

    public void markRead(UUID id, AuthUser user) {
        Notification n = notifications.findById(id).orElseThrow(() -> ApiException.notFound("La notificación"));
        if (n.user == null || !n.user.id.equals(user.id())) throw ApiException.forbidden();
        n.read = true;
    }

    public void markAllRead(AuthUser user) {
        notifications.findByUserIdAndReadFalseOrderByCreatedAtDesc(user.id()).forEach(n -> n.read = true);
    }
}
