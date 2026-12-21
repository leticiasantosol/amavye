package com.amavye.medication.controller;

import com.amavye.common.response.ApiResponse;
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

    public MedicationController(MedicationService medicationService) {
        this.medicationService = medicationService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MedicationResponse>> create(
            @Valid @RequestBody MedicationRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID ownerId = UUID.fromString(jwt.getSubject());

        MedicationResponse response = medicationService.create(request, ownerId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        201,
                        "Medicamento cadastrado com sucesso.",
                        response
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MedicationResponse>>> findAll(
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID ownerId = UUID.fromString(jwt.getSubject());

        List<MedicationResponse> medications =
                medicationService.findAll(ownerId);

        return ResponseEntity.ok(new ApiResponse<>(
                200,
                "Medicamentos encontrados.",
                medications
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MedicationResponse>> findById(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID ownerId = UUID.fromString(jwt.getSubject());

        MedicationResponse response =
                medicationService.findById(id, ownerId);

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
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID ownerId = UUID.fromString(jwt.getSubject());

        MedicationResponse response =
                medicationService.update(id, ownerId, request);

        return ResponseEntity.ok(new ApiResponse<>(
                200,
                "Medicamento atualizado com sucesso.",
                response
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deactivate(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID ownerId = UUID.fromString(jwt.getSubject());

        medicationService.deactivate(id, ownerId);

        return ResponseEntity.ok(new ApiResponse<>(
                200,
                "Medicamento desativado com sucesso.",
                null
        ));
    }
}

