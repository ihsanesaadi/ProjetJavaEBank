package com.ebank.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendCredentials(String toEmail, String nom, String prenom, String login, String password) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Vos identifiants EBank");
            message.setText(String.format(
                "Bonjour %s %s,\n\n" +
                "Bienvenue chez EBank !\n\n" +
                "Vos identifiants de connexion sont :\n" +
                "Login : %s\n" +
                "Mot de passe : %s\n\n" +
                "Nous vous recommandons de changer votre mot de passe lors de votre première connexion.\n\n" +
                "Cordialement,\n" +
                "L'équipe EBank",
                prenom, nom, login, password
            ));
            
            mailSender.send(message);
        } catch (Exception e) {
            // Log the error but don't fail the registration
            System.err.println("Erreur lors de l'envoi de l'email: " + e.getMessage());
        }
    }
}
