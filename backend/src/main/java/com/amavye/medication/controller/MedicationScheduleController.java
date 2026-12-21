package com.amavye.medication.controller;

import com.amavye.common.response.ApiResponse;
import com.amavye.family.service.FamilyLinkService;
import com.amavye.medication.dto.MedicationScheduleRequest;
import com.amavye.medication.dto.MedicationScheduleResponse;
import com.amavye.medication.service.MedicationScheduleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
public class MedicationScheduleController {

    private final MedicationScheduleService scheduleService;
    private final FamilyLinkService familyLinkService;

    public MedicationScheduleController(
            MedicationScheduleService scheduleService,
            FamilyLinkService familyLinkService
    ) {
        this.scheduleService = scheduleService;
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

    @PostMapping("/api/v1/medications/{medicationId}/schedules")
    public ResponseEntity<ApiResponse<MedicationScheduleResponse>> create(
            @PathVariable UUID medicationId,
            @Valid @RequestBody MedicationScheduleRequest request,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) UUID ownerId
    ) {
        UUID currentUserId = UUID.fromString(jwt.getSubject());
        UUID effectiveOwnerId = resolveOwnerId(ownerId, currentUserId, true);

        MedicationScheduleResponse response =
                scheduleService.create(medicationId, effectiveOwnerId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        201,
                        "Horário cadastrado com sucesso.",
                        response
                ));
    }

    @GetMapping("/api/v1/medications/{medicationId}/schedules")
    public ResponseEntity<ApiResponse<List<MedicationScheduleResponse>>> findAll(
            @PathVariable UUID medicationId,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) UUID ownerId
    ) {
        UUID currentUserId = UUID.fromString(jwt.getSubject());
        UUID effectiveOwnerId = resolveOwnerId(ownerId, currentUserId, false);

        List<MedicationScheduleResponse> schedules =
                scheduleService.findAll(medicationId, effectiveOwnerId);

        return ResponseEntity.ok(new ApiResponse<>(
                200,
                "Horários encontrados.",
                schedules
        ));
    }

    @PutMapping("/api/v1/schedules/{id}")
    public ResponseEntity<ApiResponse<MedicationScheduleResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody MedicationScheduleRequest request,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) UUID ownerId
    ) {
        UUID currentUserId = UUID.fromString(jwt.getSubject());
        UUID effectiveOwnerId = resolveOwnerId(ownerId, currentUserId, true);

        MedicationScheduleResponse response =
                scheduleService.update(id, effectiveOwnerId, request);

        return ResponseEntity.ok(new ApiResponse<>(
                200,
                "Horário atualizado com sucesso.",
                response
        ));
    }

    @DeleteMapping("/api/v1/schedules/{id}")
    public ResponseEntity<ApiResponse<Void>> deactivate(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) UUID ownerId
    ) {
        UUID currentUserId = UUID.fromString(jwt.getSubject());
        UUID effectiveOwnerId = resolveOwnerId(ownerId, currentUserId, true);

        scheduleService.deactivate(id, effectiveOwnerId);

        return ResponseEntity.ok(new ApiResponse<>(
                200,
                "Horário desativado com sucesso.",
                null
        ));
    }
}


