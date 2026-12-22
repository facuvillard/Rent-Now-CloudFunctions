package com.rentnow.api.repository;

import com.rentnow.api.model.Space;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SpaceRepository extends JpaRepository<Space, UUID> {

    List<Space> findByComplexIdAndIsEnabledTrue(UUID complexId);

    List<Space> findByComplexIdAndSpaceTypeAndIsEnabledTrue(UUID complexId, String spaceType);

    @Query("SELECT DISTINCT s.spaceType FROM Space s WHERE s.complex.id = :complexId AND s.isEnabled = true")
    List<String> findDistinctSpaceTypesByComplexId(@Param("complexId") UUID complexId);
}
