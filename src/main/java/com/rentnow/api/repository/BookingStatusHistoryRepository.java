package com.rentnow.api.repository;

import com.rentnow.api.model.*;
import java.time.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface BookingStatusHistoryRepository extends JpaRepository<BookingStatusHistory, UUID> {
    List<BookingStatusHistory> findByBookingIdInOrderByCreatedAt(Collection<UUID> bookingIds);
}
