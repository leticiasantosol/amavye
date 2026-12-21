package com.amavye.medication.repository;

import com.amavye.medication.entity.MedicationSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MedicationScheduleRepository
        extends JpaRepository<MedicationSchedule, UUID> {

    List<MedicationSchedule> findAllByMedicationIdAndActiveTrue(UUID medicationId);

    Optional<MedicationSchedule> findByIdAndMedicationOwnerId(
            UUID id,
            UUID ownerId
    );
}

