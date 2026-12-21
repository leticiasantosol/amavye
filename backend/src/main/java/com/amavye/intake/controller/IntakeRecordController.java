package com.amavye.intake.controller;

import com.amavye.common.response.ApiResponse;
import com.amavye.intake.dto.IntakeRecordAuditResponse;
import com.amavye.intake.dto.IntakeRecordCorrectionRequest;
import com.amavye.intake.dto.IntakeRecordRequest;
import com.amavye.intake.dto.IntakeRecordResponse;
import com.amavye.intake.service.IntakeRecordService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/intakes")
public class IntakeRecordController {

    private final IntakeRecordService intakeRecordService;

    public IntakeRecordController(IntakeRecordService intakeRecordService) {
        this.intakeRecordService = intakeRecordService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<IntakeRecordResponse>> create(
            @Valid @RequestBody IntakeRecordRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID ownerId = UUID.fromString(jwt.getSubject());

        IntakeRecordResponse response =
                intakeRecordService.create(request, ownerId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        201,
                        "Registro de tomada realizado com sucesso.",
                        response
                ));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<IntakeRecordResponse>>> getHistory(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID ownerId = UUID.fromString(jwt.getSubject());

        List<IntakeRecordResponse> response =
                intakeRecordService.getHistory(ownerId, date);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Histórico de tomadas consultado com sucesso.",
                        response
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<IntakeRecordResponse>> correct(
            @PathVariable UUID id,
            @Valid @RequestBody IntakeRecordCorrectionRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID ownerId = UUID.fromString(jwt.getSubject());

        IntakeRecordResponse response =
                intakeRecordService.correct(id, request, ownerId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Registro de tomada corrigido com sucesso.",
                        response
                )
        );
    }

    @GetMapping("/{id}/audit")
    public ResponseEntity<ApiResponse<List<IntakeRecordAuditResponse>>> getAuditHistory(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID ownerId = UUID.fromString(jwt.getSubject());

        List<IntakeRecordAuditResponse> response =
                intakeRecordService.getAuditHistory(id, ownerId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Histórico de correções consultado com sucesso.",
                        response
                )
        );
    }
}

