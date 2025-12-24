package com.ebank.config;

import com.ebank.entity.CompteBancaire;
import com.ebank.entity.Operation;
import com.ebank.entity.Role;
import com.ebank.entity.User;
import com.ebank.repository.CompteBancaireRepository;
import com.ebank.repository.OperationRepository;
import com.ebank.repository.RoleRepository;
import com.ebank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CompteBancaireRepository compteRepository;
    private final OperationRepository operationRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Créer les rôles s'ils n'existent pas
        Role clientRole;
        Role agentRole;
        
        if (roleRepository.count() == 0) {
            clientRole = new Role();
            clientRole.setName(Role.RoleName.CLIENT);
            roleRepository.save(clientRole);

            agentRole = new Role();
            agentRole.setName(Role.RoleName.AGENT_GUICHET);
            roleRepository.save(agentRole);

            System.out.println("Rôles initialisés avec succès");
        } else {
            clientRole = roleRepository.findByName(Role.RoleName.CLIENT)
                    .orElseThrow(() -> new RuntimeException("Role CLIENT not found"));
            agentRole = roleRepository.findByName(Role.RoleName.AGENT_GUICHET)
                    .orElseThrow(() -> new RuntimeException("Role AGENT_GUICHET not found"));
        }

        // Créer un agent par défaut pour les tests
        if (userRepository.findByLogin("admin.bank").isEmpty()) {
            User agent = new User();
                agent.setNom("Benali");
                agent.setPrenom("Karim");
                agent.setNumeroIdentite("AG001");
                agent.setDateAnniversaire(LocalDate.of(1988, 7, 22));
                agent.setEmail("k.benali@ebank.com");
                agent.setAdressePostale("45 Avenue Mohammed V, Casablanca");
                agent.setLogin("admin.bank");
                agent.setPassword(passwordEncoder.encode("Agent@EliteBank#2025"));

                Set<Role> rolesAgent = new HashSet<>();
                rolesAgent.add(agentRole);
                agent.setRoles(rolesAgent);

                userRepository.save(agent);

                System.out.println("Agent par défaut créé - Login: admin.bank");
        }

        // Créer des clients de test avec comptes bancaires
        createClientWithAccount(userRepository, compteRepository, operationRepository,
            clientRole, "fouad.alami", "Client@Elite#123", "Alami", "Fouad", "CL001",
            LocalDate.of(1993, 8, 10), "f.alami@email.com", "28 Rue des Fleurs, Rabat",
            "MA64011234567890123456", new BigDecimal("42500.00"));

        createClientWithAccount(userRepository, compteRepository, operationRepository,
            clientRole, "laila.tazi", "Banking@Secure#456", "Tazi", "Laila", "CL002",
            LocalDate.of(1990, 11, 5), "l.tazi@email.com", "156 Boulevard Zerktouni, Casablanca",
            "MA64029876543210987654", new BigDecimal("68000.00"));

        createClientWithAccount(userRepository, compteRepository, operationRepository,
            clientRole, "omar.bennani", "Elite@Pass#789", "Bennani", "Omar", "CL003",
            LocalDate.of(1987, 3, 15), "o.bennani@email.com", "72 Avenue Hassan II, Marrakech",
            "MA64013456789012345678", new BigDecimal("55200.00"));

        createClientWithAccount(userRepository, compteRepository, operationRepository,
            clientRole, "sara.idrissi", "Secure@Bank#321", "Idrissi", "Sara", "CL004",
            LocalDate.of(1995, 6, 28), "s.idrissi@email.com", "89 Rue Abdelmoumen, Agadir",
            "MA64014567890123456789", new BigDecimal("31800.00"));

        createClientWithAccount(userRepository, compteRepository, operationRepository,
            clientRole, "youssef.mansouri", "MyBank@Elite#654", "Mansouri", "Youssef", "CL005",
            LocalDate.of(1992, 9, 12), "y.mansouri@email.com", "15 Boulevard Anfa, Casablanca",
            "MA64015678901234567890", new BigDecimal("78900.00"));

        createClientWithAccount(userRepository, compteRepository, operationRepository,
            clientRole, "nadia.el.fassi", "Pass@Elite#987", "El Fassi", "Nadia", "CL006",
            LocalDate.of(1988, 12, 3), "n.elfassi@email.com", "103 Avenue des FAR, Fès",
            "MA64016789012345678901", new BigDecimal("44600.00"));
    }
    
    private void createClientWithAccount(UserRepository userRepository, 
                                         CompteBancaireRepository compteRepository,
                                         OperationRepository operationRepository,
                                         Role clientRole, String login, String password,
                                         String nom, String prenom, String numeroIdentite,
                                         LocalDate dateNaissance, String email, String adresse,
                                         String rib, BigDecimal soldeInitial) {
        if (userRepository.findByLogin(login).isEmpty()) {
            User client = new User();
            client.setNom(nom);
            client.setPrenom(prenom);
            client.setNumeroIdentite(numeroIdentite);
            client.setDateAnniversaire(dateNaissance);
            client.setEmail(email);
            client.setAdressePostale(adresse);
            client.setLogin(login);
            client.setPassword(passwordEncoder.encode(password));
            
            Set<Role> rolesClient = new HashSet<>();
            rolesClient.add(clientRole);
            client.setRoles(rolesClient);
            
            userRepository.save(client);
            
            System.out.println("Client créé - Login: " + login + ", Password: " + password);
            
            // Créer un compte bancaire
            CompteBancaire compte = new CompteBancaire();
            compte.setRib(rib);
            compte.setSolde(soldeInitial);
            compte.setStatut(CompteBancaire.StatutCompte.OUVERT);
            compte.setDateCreation(LocalDateTime.now());
            compte.setDateDerniereOperation(LocalDateTime.now());
            compte.setUser(client);
            
            compteRepository.save(compte);
            
            System.out.println("Compte créé - RIB: " + rib + ", Solde: " + soldeInitial + " MAD");
            
            // Créer des opérations de démonstration
            createSampleOperations(operationRepository, compte);
        }
    }
    
    private void createSampleOperations(OperationRepository operationRepository, CompteBancaire compte) {
        Operation op1 = new Operation();
        op1.setIntitule("Transfert reçu - Salaire mensuel");
        op1.setType(Operation.TypeOperation.CREDIT);
        op1.setDateOperation(LocalDateTime.now().minusDays(6));
        op1.setMontant(new BigDecimal("7500.00"));
        op1.setMotif("Virement salaire");
        op1.setCompte(compte);
        operationRepository.save(op1);

        Operation op2 = new Operation();
        op2.setIntitule("Paiement électricité - LYDEC");
        op2.setType(Operation.TypeOperation.DEBIT);
        op2.setDateOperation(LocalDateTime.now().minusDays(4));
        op2.setMontant(new BigDecimal("850.00"));
        op2.setRibDestinataire("MA64027777888899991111");
        op2.setMotif("Facture électricité");
        op2.setCompte(compte);
        operationRepository.save(op2);

        Operation op3 = new Operation();
        op3.setIntitule("Virement reçu - Remboursement prêt");
        op3.setType(Operation.TypeOperation.CREDIT);
        op3.setDateOperation(LocalDateTime.now().minusDays(3));
        op3.setMontant(new BigDecimal("3500.00"));
        op3.setMotif("Remboursement ami");
        op3.setCompte(compte);
        operationRepository.save(op3);

        Operation op4 = new Operation();
        op4.setIntitule("Retrait DAB - Agence Centre Ville");
        op4.setType(Operation.TypeOperation.DEBIT);
        op4.setDateOperation(LocalDateTime.now().minusDays(2));
        op4.setMontant(new BigDecimal("2000.00"));
        op4.setRibDestinataire(compte.getRib());
        op4.setMotif("Retrait espèces");
        op4.setCompte(compte);
        operationRepository.save(op4);

        Operation op5 = new Operation();
        op5.setIntitule("Paiement CB - Marjane");
        op5.setType(Operation.TypeOperation.DEBIT);
        op5.setDateOperation(LocalDateTime.now().minusDays(1));
        op5.setMontant(new BigDecimal("1250.00"));
        op5.setRibDestinataire("MA64025555666677778888");
        op5.setMotif("Achat courses");
        op5.setCompte(compte);
        operationRepository.save(op5);

        Operation op6 = new Operation();
        op6.setIntitule("Virement reçu - Freelance");
        op6.setType(Operation.TypeOperation.CREDIT);
        op6.setDateOperation(LocalDateTime.now().minusHours(18));
        op6.setMontant(new BigDecimal("4800.00"));
        op6.setMotif("Paiement projet");
        op6.setCompte(compte);
        operationRepository.save(op6);

        System.out.println("6 opérations de démonstration créées pour le compte " + compte.getRib());
    }
}