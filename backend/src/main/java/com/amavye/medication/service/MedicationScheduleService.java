package com.amavye.medication.service;

import com.amavye.common.exception.ResourceNotFoundException;
import com.amavye.medication.dto.MedicationScheduleRequest;
import com.amavye.medication.dto.MedicationScheduleResponse;
import com.amavye.medication.entity.Medication;
import com.amavye.medication.entity.MedicationSchedule;
import com.amavye.medication.repository.MedicationRepository;
import com.amavye.medication.repository.MedicationScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MedicationScheduleService {

    private final MedicationRepository medicationRepository;
    private final MedicationScheduleRepository scheduleRepository;

    public MedicationScheduleService(
            MedicationRepository medicationRepository,
            MedicationScheduleRepository scheduleRepository
    ) {
        this.medicationRepository = medicationRepository;
        this.scheduleRepository = scheduleRepository;
    }

    @Transactional
    public MedicationScheduleResponse create(
            UUID medicationId,
            UUID ownerId,
            MedicationScheduleRequest request
    ) {
        Medication medication = findActiveMedication(medicationId, ownerId);

        MedicationSchedule schedule = new MedicationSchedule();
        schedule.setMedication(medication);
        schedule.setScheduledTime(request.getScheduledTime());

        return toResponse(scheduleRepository.save(schedule));
    }

    @Transactional(readOnly = true)
    public List<MedicationScheduleResponse> findAll(
            UUID medicationId,
            UUID ownerId
    ) {
        findActiveMedication(medicationId, ownerId);

        return scheduleRepository
                .findAllByMedicationIdAndActiveTrue(medicationId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public MedicationScheduleResponse update(
            UUID id,
            UUID ownerId,
            MedicationScheduleRequest request
    ) {
        MedicationSchedule oldSchedule = findActiveSchedule(id, ownerId);

        oldSchedule.setActive(false);
        scheduleRepository.save(oldSchedule);

        MedicationSchedule newSchedule = new MedicationSchedule();
        newSchedule.setMedication(oldSchedule.getMedication());
        newSchedule.setScheduledTime(request.getScheduledTime());

        return toResponse(scheduleRepository.save(newSchedule));
    }

    @Transactional
    public void deactivate(UUID id, UUID ownerId) {
        MedicationSchedule schedule = findActiveSchedule(id, ownerId);
        schedule.setActive(false);
        scheduleRepository.save(schedule);
    }

    private Medication findActiveMedication(UUID medicationId, UUID ownerId) {
        return medicationRepository.findByIdAndOwnerId(medicationId, ownerId)
                .filter(Medication::isActive)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Medicamento não encontrado."));
    }

    private MedicationSchedule findActiveSchedule(UUID id, UUID ownerId) {
        return scheduleRepository.findByIdAndMedicationOwnerId(id, ownerId)
                .filter(MedicationSchedule::isActive)
                .filter(schedule -> schedule.getMedication().isActive())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Horário não encontrado."));
    }

    private MedicationScheduleResponse toResponse(MedicationSchedule schedule) {
        return new MedicationScheduleResponse(
                schedule.getId(),
                schedule.getMedication().getId(),
                schedule.getScheduledTime(),
                schedule.isActive(),
                schedule.getCreatedAt()
        );
    }
}

