package com.ebank.controller;

import com.ebank.dto.ApiResponse;
import com.ebank.dto.ClientRequest;
import com.ebank.dto.ClientResponse;
import com.ebank.dto.CompteRequest;
import com.ebank.dto.CompteResponse;
import com.ebank.entity.User;
import com.ebank.repository.UserRepository;
import com.ebank.service.ClientService;
import com.ebank.service.CompteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
@PreAuthorize("hasRole('AGENT_GUICHET')")
public class AgentController {

    private final ClientService clientService;
    private final CompteService compteService;
    private final UserRepository userRepository;

    @PostMapping("/clients")
    public ResponseEntity<?> ajouterClient(@Valid @RequestBody ClientRequest request) {
        try {
            ClientResponse response = clientService.ajouterClient(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/clients/search")
    public ResponseEntity<?> searchClients(@RequestParam String query) {
        try {
            List<User> clients = userRepository.findAll().stream()
                .filter(user -> user.getRoles().stream()
                    .anyMatch(role -> role.getName().toString().equals("CLIENT")))
                .filter(user ->
                    user.getNom().toLowerCase().contains(query.toLowerCase()) ||
                    user.getPrenom().toLowerCase().contains(query.toLowerCase()) ||
                    user.getNumeroIdentite().toLowerCase().contains(query.toLowerCase()) ||
                    user.getEmail().toLowerCase().contains(query.toLowerCase()))
                .limit(10)
                .collect(Collectors.toList());

            List<ClientResponse> responses = clients.stream()
                .map(user -> new ClientResponse(
                    user.getId(),
                    user.getNom(),
                    user.getPrenom(),
                    user.getNumeroIdentite(),
                    user.getEmail(),
                    user.getLogin(),
                    "Client trouvé"
                ))
                .collect(Collectors.toList());

            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/comptes")
    public ResponseEntity<?> creerCompte(@Valid @RequestBody CompteRequest request) {
        try {
            CompteResponse response = compteService.creerCompte(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(new ApiResponse(false, e.getMessage()));
        }
    }
}
