package com.amavye.information.controller;

import com.amavye.common.response.ApiResponse;
import com.amavye.information.dto.InformationSimplifyRequest;
import com.amavye.information.dto.InformationSimplifyResponse;
import com.amavye.information.dto.InformationSourceResponse;
import com.amavye.information.service.InformationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/information")
public class InformationController {

    private final InformationService informationService;

    public InformationController(InformationService informationService) {
        this.informationService = informationService;
    }

    @GetMapping("/source")
    public ResponseEntity<ApiResponse<InformationSourceResponse>> findSource(
            @RequestParam String medicationName
    ) {
        InformationSourceResponse response =
                informationService.findSource(medicationName);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        HttpStatus.OK.value(),
                        "Referência oficial disponível para consulta.",
                        response
                )
        );
    }

    @PostMapping("/simplify")
    public ResponseEntity<ApiResponse<InformationSimplifyResponse>> simplify(
            @Valid @RequestBody InformationSimplifyRequest request
    ) {
        InformationSimplifyResponse response =
                informationService.simplify(request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        HttpStatus.OK.value(),
                        response.getMessage(),
                        response
                )
        );
    }
}
