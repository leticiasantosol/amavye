package com.amavye.family.repository;

import com.amavye.family.entity.FamilyLinkAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FamilyLinkAuditRepository
        extends JpaRepository<FamilyLinkAudit, UUID> {

    List<FamilyLinkAudit> findAllByFamilyLinkIdOrderByCreatedAtDesc(
            UUID familyLinkId
    );
}
