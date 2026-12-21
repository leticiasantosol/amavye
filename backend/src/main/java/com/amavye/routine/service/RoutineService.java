package com.amavye.routine.service;

import com.amavye.intake.entity.IntakeRecord;
import com.amavye.intake.repository.IntakeRecordRepository;
import com.amavye.medication.entity.Medication;
import com.amavye.medication.entity.MedicationSchedule;
import com.amavye.medication.repository.MedicationRepository;
import com.amavye.medication.repository.MedicationScheduleRepository;
import com.amavye.routine.dto.DailyRoutineResponse;
import com.amavye.routine.dto.RoutineItemResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class RoutineService {

    private final MedicationRepository medicationRepository;
    private final MedicationScheduleRepository scheduleRepository;
    private final IntakeRecordRepository intakeRecordRepository;

    public RoutineService(
            MedicationRepository medicationRepository,
            MedicationScheduleRepository scheduleRepository,
            IntakeRecordRepository intakeRecordRepository
    ) {
        this.medicationRepository = medicationRepository;
        this.scheduleRepository = scheduleRepository;
        this.intakeRecordRepository = intakeRecordRepository;
    }

    @Transactional(readOnly = true)
    public DailyRoutineResponse getRoutine(UUID ownerId, LocalDate date) {

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();

        LocalDateTime now = LocalDateTime.now();

        List<Medication> medications =
                medicationRepository.findAllByOwnerIdAndActiveTrue(ownerId);

        List<IntakeRecord> records =
                intakeRecordRepository
                        .findAllByMedicationOwnerIdAndScheduledAtBetween(
                                ownerId,
                                start,
                                end.minusNanos(1)
                        );

        List<RoutineItemResponse> items = new ArrayList<>();

        for (Medication medication : medications) {

            List<MedicationSchedule> schedules =
                    scheduleRepository.findAllByMedicationIdAndActiveTrue(
                            medication.getId()
                    );

            for (MedicationSchedule schedule : schedules) {

                LocalDateTime scheduledAt = date.atTime(
                        schedule.getScheduledTime()
                );

                IntakeRecord record = records.stream()
                        .filter(item ->
                                item.getMedication().getId()
                                        .equals(medication.getId())
                                        && item.getScheduledAt().equals(scheduledAt)
                        )
                        .findFirst()
                        .orElse(null);

                String status;
                LocalDateTime recordedAt = null;
                UUID recordedBy = null;

                if (record != null) {
                    status = record.getStatus().name();
                    recordedAt = record.getRecordedAt();
                    recordedBy = record.getRecordedBy().getId();
                } else if (scheduledAt.isAfter(now)) {
                    status = "PENDING";
                } else {
                    status = "AWAITING_CONFIRMATION";
                }

                items.add(new RoutineItemResponse(
                        medication.getId(),
                        schedule.getId(),
                        medication.getName(),
                        medication.getDosage(),
                        scheduledAt,
                        status,
                        recordedAt,
                        recordedBy
                ));
            }
        }

        items.sort((first, second) ->
                first.getScheduledAt().compareTo(second.getScheduledAt())
        );

        return new DailyRoutineResponse(date, items);
    }
}
