package com.amavye.family.controller;

import com.amavye.common.response.ApiResponse;
import com.amavye.family.dto.FamilyLinkRequest;
import com.amavye.family.dto.FamilyLinkResponse;
import com.amavye.family.entity.FamilyPermission;
import com.amavye.family.service.FamilyLinkService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/family/links")
public class FamilyLinkController {

    private final FamilyLinkService linkService;

    public FamilyLinkController(FamilyLinkService linkService) {
        this.linkService = linkService;
    }

    @org.springframework.web.bind.annotation.GetMapping
    public java.util.List<com.amavye.family.dto.FamilyLinkView> findMine(
            @org.springframework.security.core.annotation.AuthenticationPrincipal
            org.springframework.security.oauth2.jwt.Jwt jwt) {
        return linkService.findMine(java.util.UUID.fromString(jwt.getSubject()));
    }

    @PostMapping("/request")
    public ResponseEntity<ApiResponse<FamilyLinkResponse>> requestLink(
            @Valid @RequestBody FamilyLinkRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID familyMemberId = UUID.fromString(jwt.getSubject());

        FamilyLinkResponse response =
                linkService.requestLink(request, familyMemberId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        201,
                        "Solicitação de vínculo enviada com sucesso.",
                        response
                ));
    }

    @PutMapping("/{linkId}/approve")
    public ResponseEntity<ApiResponse<FamilyLinkResponse>> approveLink(
            @PathVariable UUID linkId,
            @RequestParam FamilyPermission permission,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID ownerId = UUID.fromString(jwt.getSubject());

        FamilyLinkResponse response =
                linkService.approveLink(linkId, ownerId, permission);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Vínculo familiar aprovado com sucesso.",
                        response
                )
        );
    }

    @PutMapping("/{linkId}/reject")
    public ResponseEntity<ApiResponse<FamilyLinkResponse>> rejectLink(
            @PathVariable UUID linkId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID ownerId = UUID.fromString(jwt.getSubject());

        FamilyLinkResponse response =
                linkService.rejectLink(linkId, ownerId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Solicitação de vínculo recusada.",
                        response
                )
        );
    }

    @PutMapping("/{linkId}/revoke")
    public ResponseEntity<ApiResponse<FamilyLinkResponse>> revoke(
            @PathVariable UUID linkId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID ownerId = UUID.fromString(jwt.getSubject());

        FamilyLinkResponse response = linkService.revokeLink(
                linkId,
                ownerId
        );

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Acesso familiar revogado com sucesso.",
                        response
                )
        );
    }

}

