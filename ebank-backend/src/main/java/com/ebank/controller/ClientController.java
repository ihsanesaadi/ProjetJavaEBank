package com.ebank.controller;

import com.ebank.dto.*;
import com.ebank.service.DashboardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/client")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CLIENT')")
public class ClientController {

    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard(@RequestParam(required = false) String rib) {
        try {
            DashboardResponse response = dashboardService.getDashboard(rib);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/virement")
    public ResponseEntity<?> effectuerVirement(@Valid @RequestBody VirementRequest request) {
        try {
            ApiResponse response = dashboardService.effectuerVirement(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changerMotDePasse(@Valid @RequestBody ChangePasswordRequest request) {
        try {
            ApiResponse response = dashboardService.changerMotDePasse(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new ApiResponse(false, e.getMessage()));
        }
    }
}
