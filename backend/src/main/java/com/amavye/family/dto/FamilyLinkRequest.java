package com.amavye.family.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class FamilyLinkRequest {

    @NotBlank(message = "O código do convite é obrigatório.")
    @Size(max = 100, message = "Código de convite inválido.")
    private String code;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}

