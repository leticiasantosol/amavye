package com.amavye.intake.dto;

import com.amavye.intake.entity.IntakeStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public class IntakeRecordResponse {

    private UUID id;
    private UUID medicationId;
    private UUID scheduleId;
    private LocalDateTime scheduledAt;
    private LocalDateTime recordedAt;
    private UUID recordedBy;
    private IntakeStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public IntakeRecordResponse(
            UUID id,
            UUID medicationId,
            UUID scheduleId,
            LocalDateTime scheduledAt,
            LocalDateTime recordedAt,
            UUID recordedBy,
            IntakeStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.medicationId = medicationId;
        this.scheduleId = scheduleId;
        this.scheduledAt = scheduledAt;
        this.recordedAt = recordedAt;
        this.recordedBy = recordedBy;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getMedicationId() {
        return medicationId;
    }

    public UUID getScheduleId() {
        return scheduleId;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public UUID getRecordedBy() {
        return recordedBy;
    }

    public IntakeStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}

