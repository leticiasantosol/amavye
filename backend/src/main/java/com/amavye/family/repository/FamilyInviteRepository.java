package com.amavye.family.repository;

import com.amavye.family.entity.FamilyInvite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FamilyInviteRepository extends JpaRepository<FamilyInvite, UUID> {

    Optional<FamilyInvite> findByCodeHashAndActiveTrue(String codeHash);

    boolean existsByCodeHash(String codeHash);
}
