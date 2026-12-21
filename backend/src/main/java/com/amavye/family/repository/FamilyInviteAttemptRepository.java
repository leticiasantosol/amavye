package com.amavye.family.repository;

import com.amavye.family.entity.FamilyInviteAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FamilyInviteAttemptRepository
        extends JpaRepository<FamilyInviteAttempt, UUID> {

    Optional<FamilyInviteAttempt> findByUserId(UUID userId);
}

