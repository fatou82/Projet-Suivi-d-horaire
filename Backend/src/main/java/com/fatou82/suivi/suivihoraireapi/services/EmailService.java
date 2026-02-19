package com.fatou82.suivi.suivihoraireapi.services;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Async
public class EmailService {
    private final JavaMailSender mailSender;

    // Méthode pour envoyer une alerte d'absence à un manager
    public void envoyerAlerteAbsence(String to, String nomEmploye, String seuil) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("⚠️ ALERTE : Absence détectée - " + nomEmploye);
        message.setText("Bonjour,\n\n" +
                "Le système de suivi a détecté que " + nomEmploye +
                " n'a pas pointé son entrée aujourd'hui.\n" +
                "Le seuil d'absence de " + seuil + " est désormais dépassé.\n\n" +
                "Une alerte a été générée dans votre tableau de bord pour arbitrage.\n\n" +
                "Cordialement,\nSystème Suivi Horaire");

        mailSender.send(message);
    }

    public void envoyerRappelPause(String to, String messagePersonnel) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("🔔 RAPPEL : Pointage Pause");
        message.setText("Bonjour,\n\n" +
                messagePersonnel + "\n\n" +
                "N'oubliez pas de valider votre action sur l'application.\n\n" +
                "Cordialement,\nSystème Suivi Horaire");
        mailSender.send(message);
    }

    public void envoyerEmailBienvenue(String to, String prenom, String passwordTemporaire) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(" Bienvenue - Vos identifiants de connexion");
        message.setText("Bonjour " + prenom + ",\n\n" +
                "Votre compte a été créé avec succès dans le système de Suivi Horaire.\n\n" +
                "Voici vos identifiants temporaires :\n" +
                "📧 Email : " + to + "\n" +
                "🔑 Mot de passe : " + passwordTemporaire + "\n\n" +
                "⚠️ Pour des raisons de sécurité, veuillez vous connecter et changer votre mot de passe " +
                "dès votre première connexion dans l'onglet Profil.\n\n" +
                "Cordialement,\nL'administration");
        mailSender.send(message);
    }
}