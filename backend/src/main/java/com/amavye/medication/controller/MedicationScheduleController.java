package com.amavye.medication.controller;

import com.amavye.common.response.ApiResponse;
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

    public MedicationScheduleController(
            MedicationScheduleService scheduleService
    ) {
        this.scheduleService = scheduleService;
    }

    @PostMapping("/api/v1/medications/{medicationId}/schedules")
    public ResponseEntity<ApiResponse<MedicationScheduleResponse>> create(
            @PathVariable UUID medicationId,
            @Valid @RequestBody MedicationScheduleRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID ownerId = UUID.fromString(jwt.getSubject());

        MedicationScheduleResponse response =
                scheduleService.create(medicationId, ownerId, request);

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
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID ownerId = UUID.fromString(jwt.getSubject());

        List<MedicationScheduleResponse> schedules =
                scheduleService.findAll(medicationId, ownerId);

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
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID ownerId = UUID.fromString(jwt.getSubject());

        MedicationScheduleResponse response =
                scheduleService.update(id, ownerId, request);

        return ResponseEntity.ok(new ApiResponse<>(
                200,
                "Horário atualizado com sucesso.",
                response
        ));
    }

    @DeleteMapping("/api/v1/schedules/{id}")
    public ResponseEntity<ApiResponse<Void>> deactivate(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID ownerId = UUID.fromString(jwt.getSubject());

        scheduleService.deactivate(id, ownerId);

        return ResponseEntity.ok(new ApiResponse<>(
                200,
                "Horário desativado com sucesso.",
                null
        ));
    }
}

