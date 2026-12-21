package com.amavye.family.controller;

import com.amavye.common.response.ApiResponse;
import com.amavye.family.dto.FamilyInviteResponse;
import com.amavye.family.service.FamilyInviteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/family/invites")
public class FamilyInviteController {

    private final FamilyInviteService inviteService;

    public FamilyInviteController(FamilyInviteService inviteService) {
        this.inviteService = inviteService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FamilyInviteResponse>> createInvite(
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID ownerId = UUID.fromString(jwt.getSubject());

        FamilyInviteResponse response =
                inviteService.createInvite(ownerId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        201,
                        "Convite familiar criado com sucesso.",
                        response
                ));
    }
}

