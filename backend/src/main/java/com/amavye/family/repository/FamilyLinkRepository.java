package com.amavye.family.repository;

import com.amavye.family.entity.FamilyLink;
import com.amavye.family.entity.FamilyLinkStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FamilyLinkRepository extends JpaRepository<FamilyLink, UUID> {

    List<FamilyLink> findAllByOwnerIdAndStatus(
            UUID ownerId,
            FamilyLinkStatus status
    );

    Optional<FamilyLink> findByIdAndOwnerId(
            UUID id,
            UUID ownerId
    );

    Optional<FamilyLink> findByOwnerIdAndFamilyMemberIdAndStatus(
            UUID ownerId,
            UUID familyMemberId,
            FamilyLinkStatus status
    );

    List<FamilyLink> findAllByOwnerIdOrFamilyMemberIdOrderByCreatedAtDesc(
            UUID ownerId,
            UUID familyMemberId
    );

    long countByOwnerIdAndStatus(
            UUID ownerId,
            FamilyLinkStatus status
    );
}
