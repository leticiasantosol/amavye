package com.amavye.routine.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class RoutineItemResponse {

    private UUID medicationId;
    private UUID scheduleId;
    private String medicationName;
    private String dosage;
    private LocalDateTime scheduledAt;
    private String status;
    private LocalDateTime recordedAt;
    private UUID recordedBy;

    public RoutineItemResponse(
            UUID medicationId,
            UUID scheduleId,
            String medicationName,
            String dosage,
            LocalDateTime scheduledAt,
            String status,
            LocalDateTime recordedAt,
            UUID recordedBy
    ) {
        this.medicationId = medicationId;
        this.scheduleId = scheduleId;
        this.medicationName = medicationName;
        this.dosage = dosage;
        this.scheduledAt = scheduledAt;
        this.status = status;
        this.recordedAt = recordedAt;
        this.recordedBy = recordedBy;
    }

    public UUID getMedicationId() {
        return medicationId;
    }

    public UUID getScheduleId() {
        return scheduleId;
    }

    public String getMedicationName() {
        return medicationName;
    }

    public String getDosage() {
        return dosage;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public UUID getRecordedBy() {
        return recordedBy;
    }
}
