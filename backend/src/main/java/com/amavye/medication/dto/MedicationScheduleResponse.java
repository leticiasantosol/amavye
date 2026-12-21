package com.amavye.medication.dto;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public class MedicationScheduleResponse {

    private UUID id;
    private UUID medicationId;
    private LocalTime scheduledTime;
    private boolean active;
    private LocalDateTime createdAt;

    public MedicationScheduleResponse(
            UUID id,
            UUID medicationId,
            LocalTime scheduledTime,
            boolean active,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.medicationId = medicationId;
        this.scheduledTime = scheduledTime;
        this.active = active;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getMedicationId() {
        return medicationId;
    }

    public LocalTime getScheduledTime() {
        return scheduledTime;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

