package com.amavye.medication.repository;

import com.amavye.medication.entity.Medication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MedicationRepository extends JpaRepository<Medication, UUID> {

    List<Medication> findAllByOwnerIdAndActiveTrue(UUID ownerId);

    Optional<Medication> findByIdAndOwnerId(UUID id, UUID ownerId);
}

