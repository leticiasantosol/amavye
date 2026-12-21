package com.amavye.user.controller;

import com.amavye.common.response.ApiResponse;
import com.amavye.user.dto.AuthenticatedUserResponse;
import com.amavye.user.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AuthenticatedUserResponse>> getAuthenticatedUser(
            @AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getSubject());

        AuthenticatedUserResponse user =
                userService.getAuthenticatedUser(userId);

        ApiResponse<AuthenticatedUserResponse> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Usuário autenticado consultado com sucesso.",
                user
        );

        return ResponseEntity.ok(response);
    }
}
