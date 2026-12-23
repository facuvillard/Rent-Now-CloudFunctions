package com.rentnow.api.scheduler;

import com.rentnow.api.service.BookingService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BookingScheduler {
    private final BookingService bookings;

    BookingScheduler(BookingService bookings) { this.bookings = bookings; }

    @Scheduled(cron = "0 */10 * * * *")
    public void run() { bookings.applyAutomaticTransitions(); }
}
