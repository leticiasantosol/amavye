package com.amavye.family.dto;

import com.amavye.family.entity.FamilyLinkStatus;
import com.amavye.family.entity.FamilyPermission;

import java.time.LocalDateTime;
import java.util.UUID;

public class FamilyLinkResponse {

    private UUID id;
    private UUID ownerId;
    private UUID familyMemberId;
    private FamilyPermission permission;
    private FamilyLinkStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime revokedAt;

    public FamilyLinkResponse(
            UUID id,
            UUID ownerId,
            UUID familyMemberId,
            FamilyPermission permission,
            FamilyLinkStatus status,
            LocalDateTime createdAt,
            LocalDateTime revokedAt
    ) {
        this.id = id;
        this.ownerId = ownerId;
        this.familyMemberId = familyMemberId;
        this.permission = permission;
        this.status = status;
        this.createdAt = createdAt;
        this.revokedAt = revokedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public UUID getFamilyMemberId() {
        return familyMemberId;
    }

    public FamilyPermission getPermission() {
        return permission;
    }

    public FamilyLinkStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getRevokedAt() {
        return revokedAt;
    }
}

