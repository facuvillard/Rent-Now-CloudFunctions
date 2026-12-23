package com.rentnow.api.repository;

import com.rentnow.api.model.*;
import java.time.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface SpaceRepository extends JpaRepository<Space, UUID> {
    List<Space> findByComplexIdAndEnabledTrueOrderByName(UUID complexId);
}
