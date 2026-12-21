package com.amavye.information.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class InformationSimplifyRequest {

    @NotBlank(message = "Informe o nome do medicamento.")
    @Size(max = 150)
    private String medicationName;

    @NotBlank(message = "Informe o texto da bula.")
    @Size(max = 10000, message = "O texto deve ter no máximo 10.000 caracteres.")
    private String content;

    public String getMedicationName() {
        return medicationName;
    }

    public void setMedicationName(String medicationName) {
        this.medicationName = medicationName;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
