package com.ebank.controller;

import com.ebank.dto.ApiResponse;
import com.ebank.dto.LoginRequest;
import com.ebank.dto.LoginResponse;
import com.ebank.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            log.info("Tentative de connexion pour l'utilisateur: {}", loginRequest.getLogin());
            LoginResponse response = authService.login(loginRequest);
            log.info("Connexion réussie pour: {}", loginRequest.getLogin());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Échec de connexion pour: {} - Raison: {}", loginRequest.getLogin(), e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new LoginResponse(null, null, null, e.getMessage()));
        }
    }

    @GetMapping("/validate")
    public ResponseEntity<ApiResponse> validateToken() {
        return ResponseEntity.ok(ApiResponse.successResponse("Token valide"));
    }
}
