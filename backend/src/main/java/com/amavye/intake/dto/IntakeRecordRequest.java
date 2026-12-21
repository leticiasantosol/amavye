package com.amavye.intake.dto;

import com.amavye.intake.entity.IntakeStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public class IntakeRecordRequest {

    @NotNull(message = "O medicamento é obrigatório.")
    private UUID medicationId;

    private UUID scheduleId;

    @NotNull(message = "O horário previsto é obrigatório.")
    private LocalDateTime scheduledAt;

    @NotNull(message = "O status do registro é obrigatório.")
    private IntakeStatus status;

    public UUID getMedicationId() {
        return medicationId;
    }

    public void setMedicationId(UUID medicationId) {
        this.medicationId = medicationId;
    }

    public UUID getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(UUID scheduleId) {
        this.scheduleId = scheduleId;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public IntakeStatus getStatus() {
        return status;
    }

    public void setStatus(IntakeStatus status) {
        this.status = status;
    }
}

