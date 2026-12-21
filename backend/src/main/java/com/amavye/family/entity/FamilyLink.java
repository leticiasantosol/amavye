package com.amavye.family.entity;

import com.amavye.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "family_links")
public class FamilyLink {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "family_member_id", nullable = false)
    private User familyMember;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private FamilyPermission permission;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FamilyLinkStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public User getFamilyMember() {
        return familyMember;
    }

    public void setFamilyMember(User familyMember) {
        this.familyMember = familyMember;
    }

    public FamilyPermission getPermission() {
        return permission;
    }

    public void setPermission(FamilyPermission permission) {
        this.permission = permission;
    }

    public FamilyLinkStatus getStatus() {
        return status;
    }

    public void setStatus(FamilyLinkStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDateTime getRevokedAt() {
        return revokedAt;
    }

    public void setRevokedAt(LocalDateTime revokedAt) {
        this.revokedAt = revokedAt;
    }
}

