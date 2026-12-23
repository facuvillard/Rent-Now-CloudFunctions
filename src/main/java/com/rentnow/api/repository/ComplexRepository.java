package com.rentnow.api.repository;

import com.rentnow.api.model.*;
import java.time.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ComplexRepository extends JpaRepository<Complex, UUID> {
    List<Complex> findByEnabledTrueAndDeletedAtIsNullOrderByName();
    List<Complex> findByDeletedAtIsNullOrderByName();

    @Query("select c from Complex c join c.owners o where o.id = :ownerId and c.deletedAt is null order by c.name")
    List<Complex> findByOwner(@Param("ownerId") UUID ownerId);
}
