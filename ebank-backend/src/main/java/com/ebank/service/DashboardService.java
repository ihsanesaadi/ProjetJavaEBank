package com.ebank.service;

import com.ebank.dto.*;
import com.ebank.entity.CompteBancaire;
import com.ebank.entity.Operation;
import com.ebank.entity.User;
import com.ebank.repository.CompteBancaireRepository;
import com.ebank.repository.OperationRepository;
import com.ebank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final CompteBancaireRepository compteRepository;
    private final OperationRepository operationRepository;
    private final PasswordEncoder passwordEncoder;

    public DashboardResponse getDashboard(String rib) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByLogin(currentUsername)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        CompteBancaire compte;
        
        if (rib != null && !rib.isEmpty()) {
            // Récupérer le compte spécifié
            compte = compteRepository.findByRib(rib)
                .orElseThrow(() -> new RuntimeException("Compte non trouvé"));
            
            // Vérifier que le compte appartient à l'utilisateur
            if (!compte.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("Vous n'avez pas le droit d'accéder à cette fonctionnalité. Veuillez contacter votre administrateur.");
            }
        } else {
            // Récupérer le compte le plus récemment utilisé
            List<CompteBancaire> comptes = compteRepository.findByUserId(user.getId());
            if (comptes.isEmpty()) {
                throw new RuntimeException("Aucun compte bancaire trouvé");
            }
            
            compte = comptes.stream()
                .max(Comparator.comparing(c -> 
                    c.getDateDerniereOperation() != null ? c.getDateDerniereOperation() : c.getDateCreation()))
                .orElse(comptes.get(0));
        }

        // Récupérer les 10 dernières opérations
        List<OperationDTO> operations = operationRepository
            .findTop10ByCompteIdOrderByDateOperationDesc(compte.getId())
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());

        // Récupérer les autres comptes
        List<DashboardResponse.CompteInfo> autresComptes = compteRepository.findByUserId(user.getId())
            .stream()
            .filter(c -> !c.getId().equals(compte.getId()))
            .map(c -> new DashboardResponse.CompteInfo(c.getId(), c.getRib(), c.getSolde()))
            .collect(Collectors.toList());

        return new DashboardResponse(compte.getRib(), compte.getSolde(), operations, autresComptes);
    }

    @Transactional
    public ApiResponse effectuerVirement(VirementRequest request) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByLogin(currentUsername)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Récupérer le compte source
        CompteBancaire compteSource = compteRepository.findByRib(request.getRibSource())
            .orElseThrow(() -> new RuntimeException("Compte source non trouvé"));

        // Vérifier que le compte appartient à l'utilisateur
        if (!compteSource.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Vous n'avez pas le droit d'accéder à cette fonctionnalité. Veuillez contacter votre administrateur.");
        }

        // Vérifier que le compte n'est pas bloqué ou clôturé
        if (compteSource.getStatut() != CompteBancaire.StatutCompte.OUVERT) {
            throw new RuntimeException("Le compte est " + compteSource.getStatut().name().toLowerCase() + ". Impossible d'effectuer un virement.");
        }

        // Vérifier le solde
        if (compteSource.getSolde().compareTo(request.getMontant()) < 0) {
            throw new RuntimeException("Solde insuffisant pour effectuer ce virement");
        }

        // Récupérer le compte destinataire
        CompteBancaire compteDestinataire = compteRepository.findByRib(request.getRibDestinataire())
            .orElseThrow(() -> new RuntimeException("Compte destinataire non trouvé"));

        // Vérifier que le compte destinataire est ouvert
        if (compteDestinataire.getStatut() != CompteBancaire.StatutCompte.OUVERT) {
            throw new RuntimeException("Le compte destinataire n'est pas actif");
        }

        LocalDateTime dateOperation = LocalDateTime.now();

        // Débiter le compte source
        compteSource.setSolde(compteSource.getSolde().subtract(request.getMontant()));
        compteSource.setDateDerniereOperation(dateOperation);

        Operation debit = new Operation();
        debit.setIntitule("Virement vers " + request.getRibDestinataire());
        debit.setType(Operation.TypeOperation.DEBIT);
        debit.setDateOperation(dateOperation);
        debit.setMontant(request.getMontant());
        debit.setRibDestinataire(request.getRibDestinataire());
        debit.setMotif(request.getMotif());
        debit.setCompte(compteSource);

        // Créditer le compte destinataire
        compteDestinataire.setSolde(compteDestinataire.getSolde().add(request.getMontant()));
        compteDestinataire.setDateDerniereOperation(dateOperation);

        Operation credit = new Operation();
        credit.setIntitule("Virement de " + request.getRibSource());
        credit.setType(Operation.TypeOperation.CREDIT);
        credit.setDateOperation(dateOperation);
        credit.setMontant(request.getMontant());
        credit.setMotif(request.getMotif());
        credit.setCompte(compteDestinataire);

        // Sauvegarder les opérations
        operationRepository.save(debit);
        operationRepository.save(credit);
        compteRepository.save(compteSource);
        compteRepository.save(compteDestinataire);

        return new ApiResponse(true, "Virement effectué avec succès");
    }

    @Transactional
    public ApiResponse changerMotDePasse(ChangePasswordRequest request) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByLogin(currentUsername)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Vérifier l'ancien mot de passe
        if (!passwordEncoder.matches(request.getAncienMotDePasse(), user.getPassword())) {
            throw new RuntimeException("L'ancien mot de passe est incorrect");
        }

        // Mettre à jour le mot de passe
        user.setPassword(passwordEncoder.encode(request.getNouveauMotDePasse()));
        userRepository.save(user);

        return new ApiResponse(true, "Mot de passe changé avec succès");
    }

    private OperationDTO convertToDTO(Operation operation) {
        OperationDTO dto = new OperationDTO();
        dto.setId(operation.getId());
        dto.setIntitule(operation.getIntitule());
        dto.setType(operation.getType().name());
        dto.setDateOperation(operation.getDateOperation());
        dto.setMontant(operation.getMontant());
        dto.setMotif(operation.getMotif());
        return dto;
    }
}
