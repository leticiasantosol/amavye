package com.amavye.intake.entity;

import com.amavye.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "intake_record_audits")
public class IntakeRecordAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "intake_record_id", nullable = false)
    private IntakeRecord intakeRecord;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", nullable = false, length = 20)
    private IntakeStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 20)
    private IntakeStatus newStatus;

    @Column(name = "previous_recorded_at", nullable = false)
    private LocalDateTime previousRecordedAt;

    @Column(name = "new_recorded_at", nullable = false)
    private LocalDateTime newRecordedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by", nullable = false)
    private User changedBy;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;

    public IntakeRecordAudit() {
    }

    @PrePersist
    protected void onCreate() {
        this.changedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public IntakeRecord getIntakeRecord() {
        return intakeRecord;
    }

    public void setIntakeRecord(IntakeRecord intakeRecord) {
        this.intakeRecord = intakeRecord;
    }

    public IntakeStatus getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(IntakeStatus previousStatus) {
        this.previousStatus = previousStatus;
    }

    public IntakeStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(IntakeStatus newStatus) {
        this.newStatus = newStatus;
    }

    public LocalDateTime getPreviousRecordedAt() {
        return previousRecordedAt;
    }

    public void setPreviousRecordedAt(LocalDateTime previousRecordedAt) {
        this.previousRecordedAt = previousRecordedAt;
    }

    public LocalDateTime getNewRecordedAt() {
        return newRecordedAt;
    }

    public void setNewRecordedAt(LocalDateTime newRecordedAt) {
        this.newRecordedAt = newRecordedAt;
    }

    public User getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(User changedBy) {
        this.changedBy = changedBy;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }
}
