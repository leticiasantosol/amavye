package com.amavye.medication.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

public class MedicationScheduleRequest {

    @NotNull(message = "O horário é obrigatório.")
    private LocalTime scheduledTime;

    public LocalTime getScheduledTime() {
        return scheduledTime;
    }

    public void setScheduledTime(LocalTime scheduledTime) {
        this.scheduledTime = scheduledTime;
    }
}

