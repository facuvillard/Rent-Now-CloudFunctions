package com.rentnow.api.repository;

import com.rentnow.api.model.*;
import java.time.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ComplexClientRepository extends JpaRepository<ComplexClient, UUID> {
    List<ComplexClient> findByComplexIdOrderByFirstName(UUID complexId);
    Optional<ComplexClient> findByComplexIdAndPhone(UUID complexId, String phone);
}
