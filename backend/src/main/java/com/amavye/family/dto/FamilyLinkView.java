package com.amavye.family.dto;

import java.util.UUID;

public record FamilyLinkView(UUID id, UUID ownerId, String ownerName, String familyMemberName,
                             String permission, String status, boolean iAmOwner) {
}
