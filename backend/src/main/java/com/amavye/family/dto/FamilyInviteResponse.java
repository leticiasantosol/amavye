package com.amavye.family.dto;

import java.time.LocalDateTime;

public class FamilyInviteResponse {

    private String code;
    private LocalDateTime expiresAt;

    public FamilyInviteResponse(String code, LocalDateTime expiresAt) {
        this.code = code;
        this.expiresAt = expiresAt;
    }

    public String getCode() {
        return code;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
}

