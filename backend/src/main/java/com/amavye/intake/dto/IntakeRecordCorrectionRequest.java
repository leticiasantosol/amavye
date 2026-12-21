package com.amavye.intake.dto;

import com.amavye.intake.entity.IntakeStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class IntakeRecordCorrectionRequest {

    @NotNull(message = "O status é obrigatório.")
    private IntakeStatus status;

    @NotNull(message = "O horário registrado é obrigatório.")
    private LocalDateTime recordedAt;

    public IntakeStatus getStatus() {
        return status;
    }

    public void setStatus(IntakeStatus status) {
        this.status = status;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
}
