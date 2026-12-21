package com.amavye.intake.service;

import com.amavye.common.exception.ResourceNotFoundException;
import com.amavye.intake.dto.IntakeRecordAuditResponse;
import com.amavye.intake.dto.IntakeRecordCorrectionRequest;
import com.amavye.intake.dto.IntakeRecordRequest;
import com.amavye.intake.dto.IntakeRecordResponse;
import com.amavye.intake.entity.IntakeRecord;
import com.amavye.intake.entity.IntakeRecordAudit;
import com.amavye.intake.repository.IntakeRecordAuditRepository;
import com.amavye.intake.repository.IntakeRecordRepository;
import com.amavye.medication.entity.Medication;
import com.amavye.medication.entity.MedicationSchedule;
import com.amavye.medication.repository.MedicationRepository;
import com.amavye.medication.repository.MedicationScheduleRepository;
import com.amavye.user.entity.User;
import com.amavye.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class IntakeRecordService {

    private final IntakeRecordRepository intakeRecordRepository;
    private final MedicationRepository medicationRepository;
    private final MedicationScheduleRepository scheduleRepository;
    private final UserRepository userRepository;
    private final IntakeRecordAuditRepository auditRepository;

    public IntakeRecordService(
            IntakeRecordRepository intakeRecordRepository,
            MedicationRepository medicationRepository,
            MedicationScheduleRepository scheduleRepository,
            UserRepository userRepository,
            IntakeRecordAuditRepository auditRepository
    ) {
        this.intakeRecordRepository = intakeRecordRepository;
        this.medicationRepository = medicationRepository;
        this.scheduleRepository = scheduleRepository;
        this.userRepository = userRepository;
        this.auditRepository = auditRepository;
    }

    @Transactional
    public IntakeRecordResponse create(
            IntakeRecordRequest request,
            UUID ownerId
    ) {
        Medication medication = medicationRepository
                .findByIdAndOwnerId(request.getMedicationId(), ownerId)
                .filter(Medication::isActive)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Medicamento não encontrado.")
                );

        if (request.getScheduledAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Não é possível registrar uma tomada com horário futuro."
            );
        }

        boolean alreadyExists = intakeRecordRepository
                .existsByMedicationIdAndScheduledAt(
                        request.getMedicationId(),
                        request.getScheduledAt()
                );

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "Já existe um registro para esse horário."
            );
        }

        MedicationSchedule schedule = null;

        if (request.getScheduleId() != null) {
            schedule = scheduleRepository
                    .findByIdAndMedicationOwnerId(
                            request.getScheduleId(),
                            ownerId
                    )
                    .filter(MedicationSchedule::isActive)
                    .filter(item -> item.getMedication().isActive())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Horário não encontrado.")
                    );

            if (!schedule.getMedication().getId()
                    .equals(medication.getId())) {
                throw new ResourceNotFoundException("Horário não encontrado.");
            }
        }

        User recordedBy = userRepository.findById(ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Usuário não encontrado.")
                );

        IntakeRecord record = new IntakeRecord();
        record.setMedication(medication);
        record.setSchedule(schedule);
        record.setScheduledAt(request.getScheduledAt());
        record.setRecordedAt(LocalDateTime.now());
        record.setRecordedBy(recordedBy);
        record.setStatus(request.getStatus());

        IntakeRecord saved = intakeRecordRepository.save(record);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<IntakeRecordResponse> getHistory(
            UUID ownerId,
            LocalDate date
    ) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();

        List<IntakeRecord> records =
                intakeRecordRepository
                        .findAllByMedicationOwnerIdAndScheduledAtBetween(
                                ownerId,
                                start,
                                end.minusNanos(1)
                        );

        return records.stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public IntakeRecordResponse correct(
            UUID recordId,
            IntakeRecordCorrectionRequest request,
            UUID ownerId
    ) {
        IntakeRecord record = intakeRecordRepository
                .findByIdAndMedicationOwnerId(recordId, ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Registro de tomada não encontrado.")
                );

        User changedBy = userRepository.findById(ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Usuário não encontrado.")
                );

        if (request.getRecordedAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "O horário registrado não pode estar no futuro."
            );
        }

        IntakeRecordAudit audit = new IntakeRecordAudit();
        audit.setIntakeRecord(record);
        audit.setPreviousStatus(record.getStatus());
        audit.setNewStatus(request.getStatus());
        audit.setPreviousRecordedAt(record.getRecordedAt());
        audit.setNewRecordedAt(request.getRecordedAt());
        audit.setChangedBy(changedBy);

        auditRepository.save(audit);

        record.setStatus(request.getStatus());
        record.setRecordedAt(request.getRecordedAt());

        IntakeRecord updated = intakeRecordRepository.save(record);

        return toResponse(updated);
    }

    @Transactional(readOnly = true)
    public List<IntakeRecordAuditResponse> getAuditHistory(
            UUID recordId,
            UUID ownerId
    ) {
        intakeRecordRepository
                .findByIdAndMedicationOwnerId(recordId, ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Registro de tomada não encontrado."
                        )
                );

        return auditRepository
                .findAllByIntakeRecordIdOrderByChangedAtDesc(recordId)
                .stream()
                .map(audit -> new IntakeRecordAuditResponse(
                        audit.getId(),
                        audit.getIntakeRecord().getId(),
                        audit.getPreviousStatus(),
                        audit.getNewStatus(),
                        audit.getPreviousRecordedAt(),
                        audit.getNewRecordedAt(),
                        audit.getChangedBy().getId(),
                        audit.getChangedAt()
                ))
                .toList();
    }

    private IntakeRecordResponse toResponse(IntakeRecord record) {
        return new IntakeRecordResponse(
                record.getId(),
                record.getMedication().getId(),
                record.getSchedule() != null
                        ? record.getSchedule().getId() : null,
                record.getScheduledAt(),
                record.getRecordedAt(),
                record.getRecordedBy().getId(),
                record.getStatus(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }
}

