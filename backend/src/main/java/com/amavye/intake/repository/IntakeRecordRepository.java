package com.amavye.intake.repository;

import com.amavye.intake.entity.IntakeRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IntakeRecordRepository extends JpaRepository<IntakeRecord, UUID> {

    List<IntakeRecord> findAllByMedicationIdAndScheduledAtBetween(
            UUID medicationId,
            java.time.LocalDateTime start,
            java.time.LocalDateTime end
    );

    Optional<IntakeRecord> findByIdAndMedicationOwnerId(
            UUID id,
            UUID ownerId
    );

    boolean existsByMedicationIdAndScheduledAt(
            UUID medicationId,
            java.time.LocalDateTime scheduledAt
    );

    List<IntakeRecord> findAllByMedicationOwnerIdAndScheduledAtBetween(
            UUID ownerId,
            java.time.LocalDateTime start,
            java.time.LocalDateTime end
    );
}
