package com.rentnow.api.repository;

import com.rentnow.api.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {
    List<Review> findByComplexIdOrderByCreatedAtDesc(UUID complexId);

    @Query("SELECT AVG(r.score) FROM Review r WHERE r.complex.id = :complexId")
    Double calculateAverageRatingByComplexId(@Param("complexId") UUID complexId);
}
