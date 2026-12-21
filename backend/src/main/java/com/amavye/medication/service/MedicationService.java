package com.amavye.medication.service;

import com.amavye.common.exception.ResourceNotFoundException;
import com.amavye.medication.dto.MedicationRequest;
import com.amavye.medication.dto.MedicationResponse;
import com.amavye.medication.entity.Medication;
import com.amavye.medication.repository.MedicationRepository;
import com.amavye.user.entity.User;
import com.amavye.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MedicationService {

    private final MedicationRepository medicationRepository;
    private final UserRepository userRepository;

    public MedicationService(
            MedicationRepository medicationRepository,
            UserRepository userRepository
    ) {
        this.medicationRepository = medicationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public MedicationResponse create(MedicationRequest request, UUID ownerId) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));

        Medication medication = new Medication();
        medication.setOwner(owner);
        medication.setCreatedBy(owner);
        medication.setName(request.getName());
        medication.setPresentation(request.getPresentation());
        medication.setDosage(request.getDosage());
        medication.setNotes(request.getNotes());

        Medication saved = medicationRepository.save(medication);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<MedicationResponse> findAll(UUID ownerId) {
        return medicationRepository.findAllByOwnerIdAndActiveTrue(ownerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MedicationResponse findById(UUID id, UUID ownerId) {
        Medication medication = medicationRepository
                .findByIdAndOwnerId(id, ownerId)
                .filter(Medication::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Medicamento não encontrado."));

        return toResponse(medication);
    }

    @Transactional
    public MedicationResponse update(
            UUID id,
            UUID ownerId,
            MedicationRequest request
    ) {
        Medication medication = medicationRepository
                .findByIdAndOwnerId(id, ownerId)
                .filter(Medication::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Medicamento não encontrado."));

        medication.setName(request.getName());
        medication.setPresentation(request.getPresentation());
        medication.setDosage(request.getDosage());
        medication.setNotes(request.getNotes());

        Medication updated = medicationRepository.save(medication);

        return toResponse(updated);
    }

    @Transactional
    public void deactivate(UUID id, UUID ownerId) {
        Medication medication = medicationRepository
                .findByIdAndOwnerId(id, ownerId)
                .filter(Medication::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Medicamento não encontrado."));

        medication.setActive(false);

        medicationRepository.save(medication);
    }

    private MedicationResponse toResponse(Medication medication) {
        return new MedicationResponse(
                medication.getId(),
                medication.getName(),
                medication.getPresentation(),
                medication.getDosage(),
                medication.getNotes(),
                medication.isActive(),
                medication.getCreatedAt()
        );
    }
}

