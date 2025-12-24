package com.ebank.service;

import com.ebank.dto.CompteRequest;
import com.ebank.dto.CompteResponse;
import com.ebank.entity.CompteBancaire;
import com.ebank.entity.User;
import com.ebank.repository.CompteBancaireRepository;
import com.ebank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CompteService {

    private final CompteBancaireRepository compteRepository;
    private final UserRepository userRepository;

    @Transactional
    public CompteResponse creerCompte(CompteRequest request) {
        // Vérifier si le RIB existe déjà
        if (compteRepository.existsByRib(request.getRib())) {
            throw new RuntimeException("Un compte avec ce RIB existe déjà");
        }

        // Valider le RIB (exemple simple - à adapter selon les règles métier)
        if (!isValidRib(request.getRib())) {
            throw new RuntimeException("Le RIB n'est pas valide");
        }

        // Vérifier si le client existe
        User user = userRepository.findByNumeroIdentite(request.getNumeroIdentite())
            .orElseThrow(() -> new RuntimeException("Client avec le numéro d'identité " + 
                request.getNumeroIdentite() + " non trouvé"));

        // Créer le compte
        CompteBancaire compte = new CompteBancaire();
        compte.setRib(request.getRib());
        compte.setSolde(BigDecimal.ZERO);
        compte.setStatut(CompteBancaire.StatutCompte.OUVERT);
        compte.setDateCreation(LocalDateTime.now());
        compte.setUser(user);

        CompteBancaire savedCompte = compteRepository.save(compte);

        CompteResponse response = new CompteResponse();
        response.setId(savedCompte.getId());
        response.setRib(savedCompte.getRib());
        response.setSolde(savedCompte.getSolde());
        response.setStatut(savedCompte.getStatut().name());
        response.setNomClient(user.getPrenom() + " " + user.getNom());
        response.setMessage("Compte bancaire créé avec succès");

        return response;
    }

    private boolean isValidRib(String rib) {
        // Validation simple : le RIB doit contenir uniquement des chiffres et avoir une longueur minimale
        // À adapter selon les règles métier réelles
        return rib != null && rib.matches("\\d{16,24}");
    }
}
