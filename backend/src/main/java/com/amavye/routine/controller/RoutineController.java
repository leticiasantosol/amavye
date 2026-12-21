package com.amavye.routine.controller;

import com.amavye.common.response.ApiResponse;
import com.amavye.family.service.FamilyLinkService;
import com.amavye.routine.dto.DailyRoutineResponse;
import com.amavye.routine.service.RoutineService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/routine")
public class RoutineController {

    private final RoutineService routineService;
    private final FamilyLinkService familyLinkService;

    public RoutineController(
            RoutineService routineService,
            FamilyLinkService familyLinkService
    ) {
        this.routineService = routineService;
        this.familyLinkService = familyLinkService;
    }

    private UUID resolveOwnerId(
            UUID requestedOwnerId,
            UUID currentUserId
    ) {
        if (requestedOwnerId == null || requestedOwnerId.equals(currentUserId)) {
            return currentUserId;
        }

        familyLinkService.validateFamilyAccess(
                requestedOwnerId,
                currentUserId,
                false
        );

        return requestedOwnerId;
    }

    @GetMapping("/today")
    public ResponseEntity<ApiResponse<DailyRoutineResponse>> getToday(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) UUID ownerId
    ) {
        UUID currentUserId = UUID.fromString(jwt.getSubject());
        UUID effectiveOwnerId = resolveOwnerId(ownerId, currentUserId);

        DailyRoutineResponse response =
                routineService.getRoutine(effectiveOwnerId, LocalDate.now());

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Rotina diária consultada com sucesso.",
                        response
                )
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<DailyRoutineResponse>> getByDate(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) UUID ownerId
    ) {
        UUID currentUserId = UUID.fromString(jwt.getSubject());
        UUID effectiveOwnerId = resolveOwnerId(ownerId, currentUserId);

        DailyRoutineResponse response =
                routineService.getRoutine(effectiveOwnerId, date);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Rotina consultada com sucesso.",
                        response
                )
        );
    }
}


