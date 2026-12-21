package com.amavye.intake.dto;

import com.amavye.intake.entity.IntakeStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public class IntakeRecordAuditResponse {

    private UUID id;
    private UUID intakeRecordId;
    private IntakeStatus previousStatus;
    private IntakeStatus newStatus;
    private LocalDateTime previousRecordedAt;
    private LocalDateTime newRecordedAt;
    private UUID changedBy;
    private LocalDateTime changedAt;

    public IntakeRecordAuditResponse(
            UUID id,
            UUID intakeRecordId,
            IntakeStatus previousStatus,
            IntakeStatus newStatus,
            LocalDateTime previousRecordedAt,
            LocalDateTime newRecordedAt,
            UUID changedBy,
            LocalDateTime changedAt
    ) {
        this.id = id;
        this.intakeRecordId = intakeRecordId;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.previousRecordedAt = previousRecordedAt;
        this.newRecordedAt = newRecordedAt;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getIntakeRecordId() {
        return intakeRecordId;
    }

    public IntakeStatus getPreviousStatus() {
        return previousStatus;
    }

    public IntakeStatus getNewStatus() {
        return newStatus;
    }

    public LocalDateTime getPreviousRecordedAt() {
        return previousRecordedAt;
    }

    public LocalDateTime getNewRecordedAt() {
        return newRecordedAt;
    }

    public UUID getChangedBy() {
        return changedBy;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }
}
