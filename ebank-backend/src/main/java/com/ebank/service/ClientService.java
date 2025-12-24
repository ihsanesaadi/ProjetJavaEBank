package com.ebank.service;

import com.ebank.dto.ClientRequest;
import com.ebank.dto.ClientResponse;
import com.ebank.entity.Role;
import com.ebank.entity.User;
import com.ebank.repository.RoleRepository;
import com.ebank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Transactional
    public ClientResponse ajouterClient(ClientRequest request) {
        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Un client avec cet email existe déjà");
        }

        // Vérifier si le numéro d'identité existe déjà
        if (userRepository.existsByNumeroIdentite(request.getNumeroIdentite())) {
            throw new RuntimeException("Un client avec ce numéro d'identité existe déjà");
        }

        // Générer login et mot de passe
        String login = generateLogin(request.getNom(), request.getPrenom());
        String password = generatePassword();

        // Récupérer le rôle CLIENT
        Role clientRole = roleRepository.findByName(Role.RoleName.CLIENT)
            .orElseThrow(() -> new RuntimeException("Rôle CLIENT non trouvé"));

        // Créer l'utilisateur
        User user = new User();
        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setNumeroIdentite(request.getNumeroIdentite());
        user.setDateAnniversaire(request.getDateAnniversaire());
        user.setEmail(request.getEmail());
        user.setAdressePostale(request.getAdressePostale());
        user.setLogin(login);
        user.setPassword(passwordEncoder.encode(password));
        
        Set<Role> roles = new HashSet<>();
        roles.add(clientRole);
        user.setRoles(roles);

        User savedUser = userRepository.save(user);

        // Envoyer email avec les identifiants
        emailService.sendCredentials(
            savedUser.getEmail(),
            savedUser.getNom(),
            savedUser.getPrenom(),
            login,
            password
        );

        ClientResponse response = new ClientResponse();
        response.setId(savedUser.getId());
        response.setNom(savedUser.getNom());
        response.setPrenom(savedUser.getPrenom());
        response.setNumeroIdentite(savedUser.getNumeroIdentite());
        response.setEmail(savedUser.getEmail());
        response.setLogin(login);
        response.setMessage("Client créé avec succès. Les identifiants ont été envoyés par email.");

        return response;
    }

    private String generateLogin(String nom, String prenom) {
        String baseLogin = prenom.toLowerCase() + "." + nom.toLowerCase();
        baseLogin = baseLogin.replaceAll("[^a-z.]", "");
        
        String login = baseLogin;
        int counter = 1;
        while (userRepository.findByLogin(login).isPresent()) {
            login = baseLogin + counter;
            counter++;
        }
        
        return login;
    }

    private String generatePassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();
        
        for (int i = 0; i < 12; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }
        
        return password.toString();
    }
}
