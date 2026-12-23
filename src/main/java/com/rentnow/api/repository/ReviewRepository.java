package com.rentnow.api.repository;

import com.rentnow.api.model.*;
import java.time.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, UUID> {
    List<Review> findByComplexIdOrderByCreatedAtDesc(UUID complexId);
    boolean existsByBookingId(UUID bookingId);

    @Query("select avg(r.score) from Review r where r.complex.id = :complexId")
    Double averageScore(@Param("complexId") UUID complexId);
}
