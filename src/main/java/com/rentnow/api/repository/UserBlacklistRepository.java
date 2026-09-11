package com.rentnow.api.repository;

import com.rentnow.api.model.UserBlacklist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserBlacklistRepository extends JpaRepository<UserBlacklist, UUID> {
    Optional<UserBlacklist> findByUserId(UUID userId);
}
