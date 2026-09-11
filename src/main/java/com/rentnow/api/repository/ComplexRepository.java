package com.rentnow.api.repository;

import com.rentnow.api.model.Complex;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ComplexRepository extends JpaRepository<Complex, UUID> {

    List<Complex> findByIsEnabledTrue();

    List<Complex> findByIsEnabledTrueAndCityIgnoreCase(String city);

    List<Complex> findByIsEnabledTrueAndProvinceIgnoreCaseAndCityIgnoreCase(String province, String city);

    @Query("SELECT c FROM Complex c JOIN c.owners o WHERE o.id = :ownerId")
    List<Complex> findByOwnerId(@Param("ownerId") UUID ownerId);

    @Query(value = """
        SELECT c.*, (
            6371000 * acos(
                cos(radians(:lat)) * cos(radians(c.latitude)) *
                cos(radians(c.longitude) - radians(:lng)) +
                sin(radians(:lat)) * sin(radians(c.latitude))
            )
        ) AS distance
        FROM complexes c
        WHERE c.is_enabled = true
          AND c.latitude IS NOT NULL
          AND c.longitude IS NOT NULL
          AND (
            6371000 * acos(
                cos(radians(:lat)) * cos(radians(c.latitude)) *
                cos(radians(c.longitude) - radians(:lng)) +
                sin(radians(:lat)) * sin(radians(c.latitude))
            )
          ) <= :radius
        ORDER BY distance ASC
        """, nativeQuery = true)
    List<Complex> findNearbyComplexes(
        @Param("lat") double lat,
        @Param("lng") double lng,
        @Param("radius") double radius
    );
}
