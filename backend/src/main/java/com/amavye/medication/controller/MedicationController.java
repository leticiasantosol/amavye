package com.amavye.medication.controller;

import com.amavye.common.response.ApiResponse;
import com.amavye.family.service.FamilyLinkService;
import com.amavye.medication.dto.MedicationRequest;
import com.amavye.medication.dto.MedicationResponse;
import com.amavye.medication.service.MedicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/medications")
public class MedicationController {

    private final MedicationService medicationService;
    private final FamilyLinkService familyLinkService;

    public MedicationController(
            MedicationService medicationService,
            FamilyLinkService familyLinkService
    ) {
        this.medicationService = medicationService;
        this.familyLinkService = familyLinkService;
    }

    private UUID resolveOwnerId(
            UUID requestedOwnerId,
            UUID currentUserId,
            boolean requiresOrganizationSupport
    ) {
        if (requestedOwnerId == null || requestedOwnerId.equals(currentUserId)) {
            return currentUserId;
        }

        familyLinkService.validateFamilyAccess(
                requestedOwnerId,
                currentUserId,
                requiresOrganizationSupport
        );

        return requestedOwnerId;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MedicationResponse>> create(
            @Valid @RequestBody MedicationRequest request,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) UUID ownerId
    ) {
        UUID currentUserId = UUID.fromString(jwt.getSubject());
        UUID effectiveOwnerId = resolveOwnerId(ownerId, currentUserId, true);

        MedicationResponse response =
                medicationService.create(request, effectiveOwnerId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        201,
                        "Medicamento cadastrado com sucesso.",
                        response
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MedicationResponse>>> findAll(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) UUID ownerId
    ) {
        UUID currentUserId = UUID.fromString(jwt.getSubject());
        UUID effectiveOwnerId = resolveOwnerId(ownerId, currentUserId, false);

        List<MedicationResponse> medications =
                medicationService.findAll(effectiveOwnerId);

        return ResponseEntity.ok(new ApiResponse<>(
                200,
                "Medicamentos encontrados.",
                medications
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MedicationResponse>> findById(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) UUID ownerId
    ) {
        UUID currentUserId = UUID.fromString(jwt.getSubject());
        UUID effectiveOwnerId = resolveOwnerId(ownerId, currentUserId, false);

        MedicationResponse response =
                medicationService.findById(id, effectiveOwnerId);

        return ResponseEntity.ok(new ApiResponse<>(
                200,
                "Medicamento encontrado.",
                response
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MedicationResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody MedicationRequest request,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) UUID ownerId
    ) {
        UUID currentUserId = UUID.fromString(jwt.getSubject());
        UUID effectiveOwnerId = resolveOwnerId(ownerId, currentUserId, true);

        MedicationResponse response =
                medicationService.update(id, effectiveOwnerId, request);

        return ResponseEntity.ok(new ApiResponse<>(
                200,
                "Medicamento atualizado com sucesso.",
                response
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deactivate(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) UUID ownerId
    ) {
        UUID currentUserId = UUID.fromString(jwt.getSubject());
        UUID effectiveOwnerId = resolveOwnerId(ownerId, currentUserId, true);

        medicationService.deactivate(id, effectiveOwnerId);

        return ResponseEntity.ok(new ApiResponse<>(
                200,
                "Medicamento desativado com sucesso.",
                null
        ));
    }
}


