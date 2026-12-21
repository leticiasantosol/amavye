package com.amavye.intake.repository;

import com.amavye.intake.entity.IntakeRecordAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface IntakeRecordAuditRepository
        extends JpaRepository<IntakeRecordAudit, UUID> {

    List<IntakeRecordAudit> findAllByIntakeRecordIdOrderByChangedAtDesc(
            UUID intakeRecordId
    );
}