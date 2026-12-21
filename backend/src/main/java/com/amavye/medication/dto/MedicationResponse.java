package com.amavye.medication.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class MedicationResponse {

    private UUID id;
    private String name;
    private String presentation;
    private String dosage;
    private String notes;
    private boolean active;
    private LocalDateTime createdAt;

    public MedicationResponse(
            UUID id,
            String name,
            String presentation,
            String dosage,
            String notes,
            boolean active,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.name = name;
        this.presentation = presentation;
        this.dosage = dosage;
        this.notes = notes;
        this.active = active;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPresentation() {
        return presentation;
    }

    public String getDosage() {
        return dosage;
    }

    public String getNotes() {
        return notes;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

