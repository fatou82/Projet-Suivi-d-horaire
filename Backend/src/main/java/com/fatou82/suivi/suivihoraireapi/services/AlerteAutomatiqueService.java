package com.fatou82.suivi.suivihoraireapi.services;

import com.fatou82.suivi.suivihoraireapi.annotations.LogAction;
import com.fatou82.suivi.suivihoraireapi.dto.AlerteRhDTO;
import com.fatou82.suivi.suivihoraireapi.entities.Alerte;
import com.fatou82.suivi.suivihoraireapi.entities.Employe;
import com.fatou82.suivi.suivihoraireapi.entities.Pointage;
import com.fatou82.suivi.suivihoraireapi.entities.RegleConfiguration;
import com.fatou82.suivi.suivihoraireapi.enums.AbsenceStatus;
import com.fatou82.suivi.suivihoraireapi.repositories.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AlerteAutomatiqueService {

    private final EmployeRepository employeRepo;
    private final PointageRepository pointageRepo;
    private final CongeEffectifRepository congeRepo;
    private final AlerteRepository alerteRepo;
    private final RegleConfigurationRepository configRepo;
    private final EmailService emailService;

    @Transactional
    @LogAction(actionType = "ARBITRER_ABSENCE", entite = "Alerte")
    public void arbitrerAbsence(Long alerteId, String justification, boolean estDeductible) {
        Alerte alerte = alerteRepo.findById(alerteId)
                .orElseThrow(() -> new RuntimeException("Alerte non trouvée"));

        alerte.setJustificationManager(justification);
        alerte.setEstDeductible(estDeductible);
        alerte.setType(AbsenceStatus.ABSENCE_JUSTIFIEE);
        alerte.setEstTraitee(true);

        // Si le manager arbitre que c'est un congé à déduire (oubli de l'employé)
        if (estDeductible) {
            deduireDuSolde(alerte.getEmploye(), 1);
        }

        alerteRepo.save(alerte);
    }

    public List<Alerte> getAlertesNonTraitees(Long managerId) {
        return alerteRepo.findAlertesNonTraiteesParManager(managerId);
    }

    private void deduireDuSolde(Employe employe, int jours) {
        if (employe.getSoldeConge() != null) {
            employe.setSoldeConge(employe.getSoldeConge() - jours);
            employeRepo.save(employe);
        }
    }

    public List<Alerte> getAllAlertesDuJour(LocalDate date) {
        return alerteRepo.findByDateAbsence(date);
    }

    public List<Alerte> getHistoriqueEquipe(Long managerId, LocalDate date) {
        if (date == null) {
            // Appelle la méthode qui récupère tout (déjà dans ton repo)
            return alerteRepo.findAllByManagerId(managerId);
        } else {
            // Crée une petite méthode simple dans ton repo : findByManagerIdAndDateAbsence
            return alerteRepo.findByManagerIdAndDateAbsence(managerId, date);
        }
    }

    @Scheduled(cron = "0 0/15 7-19 * * MON-FRI", zone = "Africa/Bamako")
    @Transactional
    public void scanDynamique() {
        LocalDate hoy = LocalDate.now();

        // 1. Déterminer le jour actuel en majuscules (ex: LUNDI, VENDREDI)
        String jourCle = hoy.getDayOfWeek()
                .getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.FRENCH)
                .toUpperCase();

        // 2. Vérifier si aujourd'hui est un jour travaillé
        boolean estJourTravaille = configRepo.findByNomCle(jourCle + "_ACTIF")
                .map(r -> "true".equalsIgnoreCase(r.getValeur())) // On vérifie que c'est bien "true"
                .orElse(false); // SI LA CLÉ N'EXISTE PAS = ON NE SCANNE PAS (SÉCURITÉ)

        if (!estJourTravaille) {
            System.out.println("Scan annulé : " + jourCle + " est un jour de repos ou non configuré.");
            return;
        }

        LocalTime ahora = LocalTime.now();
        // 3. Récupération des seuils spécifiques au JOUR ACTUEL
        // Heure de début théorique (ex: 07:30 le vendredi au lieu de 08:00)
        LocalTime heureDebutTheorique = configRepo.findByNomCle(jourCle + "_DEBUT")
                .map(r -> LocalTime.parse(r.getValeur()))
                .orElse(LocalTime.of(8, 0));

        // On calcule dynamiquement le seuil de retard (Heure début + marge de 15 min par exemple)
        // Ou tu peux créer des clés LUNDI_RETARD si tu veux être ultra précis.
        LocalTime seuilRetard = heureDebutTheorique.plusMinutes(15);

        // Heure limite absence (On peut la rendre dépendante de l'heure de début du jour)
        // Ici, on récupère ta clé globale HEURE_LIMITE_ABSENCE ou on en crée une par jour
        LocalTime seuilAbsence = configRepo.findByNomCle("HEURE_LIMITE_ABSENCE")
                .map(r -> LocalTime.parse(r.getValeur()))
                .orElse(LocalTime.of(10, 0));

        List<Employe> tousLesEmployes = employeRepo.findAllByActifTrue();

        for (Employe emp : tousLesEmployes) {
            boolean aUnConge = congeRepo.existsByEmployeIdAndDateConge(emp.getId(), hoy);
            Optional<Pointage> p = pointageRepo.findPointageEntree(emp.getId(), hoy.atStartOfDay(), hoy.atTime(23, 59));

            if (p.isEmpty()) {
                if (aUnConge) {
                    mettreAJourOuCreerAlerte(emp, hoy, AbsenceStatus.CONGE, "En congé : Planning validé", null, seuilAbsence);
                } else if (ahora.isAfter(seuilAbsence)) {
                    mettreAJourOuCreerAlerte(emp, hoy, AbsenceStatus.ABSENCE_NON_JUSTIFIEE,
                            "Absence confirmée : Seuil de " + seuilAbsence + " atteint.", null, seuilAbsence);
                } else if (ahora.isAfter(seuilRetard)) {
                    mettreAJourOuCreerAlerte(emp, hoy, AbsenceStatus.RETARD,
                            "En attente de pointage depuis " + seuilRetard + " (Début prévu à " + heureDebutTheorique + ")", null, seuilAbsence);
                }
            } else {
                LocalTime entree = p.get().getHeurePointage().toLocalTime();
                if (entree.isAfter(seuilRetard)) {
                    mettreAJourOuCreerAlerte(emp, hoy, AbsenceStatus.RETARD,
                            "Retard enregistré : Arrivée à " + entree + " (Prévu: " + heureDebutTheorique + ")", p.get(), seuilAbsence);
                }
            }
        }
    }

    // La méthode privée reste la même, elle est maintenant correctement appelée
    private void mettreAJourOuCreerAlerte(Employe emp, LocalDate date, AbsenceStatus nouveauType, String motif, Pointage pointageEntree, LocalTime seuilApplique) {
        Optional<Alerte> alerteExistante = alerteRepo.findByEmployeIdAndDateAbsence(emp.getId(), date);
        boolean aUnConge = congeRepo.existsByEmployeIdAndDateConge(emp.getId(), date);

        String heureArrivee = (pointageEntree != null)
                ? pointageEntree.getHeurePointage().toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
                : null;

        // --- 1. GESTION DU STATUT CONGÉ ---
        if (aUnConge) {
            // CHANGEMENT ICI : On utilise le type CONGE au lieu de ABSENCE_JUSTIFIEE
            nouveauType = AbsenceStatus.CONGE;

            String motifConge = congeRepo.findMotifByEmployeAndDate(emp.getId(), date);
            motif = (motifConge != null && motifConge.contains("Saisie RH"))
                    ? "En congé : Saisie manuelle RH"
                    : "En congé : Planning validé";
        }

        // --- 2. LOGIQUE D'ENVOI D'EMAIL ---
        if (nouveauType == AbsenceStatus.ABSENCE_NON_JUSTIFIEE && !aUnConge) {
            boolean estPremierSignalement = alerteExistante.isEmpty() || alerteExistante.get().getType() != AbsenceStatus.ABSENCE_NON_JUSTIFIEE;
            if (estPremierSignalement) {
                envoyerEmailsAuxManagers(emp, seuilApplique);
            }
        }

        // --- 3. SAUVEGARDE OU MISE À JOUR ---
        Alerte alerteASauver = alerteExistante.orElse(new Alerte());

        if (alerteExistante.isEmpty()) {
            alerteASauver.setEmploye(emp);
            alerteASauver.setDateAbsence(date);
        }

        // Le congé gagne toujours sur une alerte non traitée
        if (!alerteASauver.isEstTraitee() || aUnConge) {
            alerteASauver.setType(nouveauType);
            alerteASauver.setMotifAutomatique(motif);

            if (heureArrivee != null) {
                alerteASauver.setHeurePointageEffectif(heureArrivee);
            }

            // Si c'est un congé, on valide et on garde ta justification système
            if (aUnConge) {
                alerteASauver.setEstTraitee(true);
                alerteASauver.setJustificationManager("Approuvé par le système (Congé)");
            }

            alerteRepo.save(alerteASauver);
        }
    }

    // Petite méthode utilitaire pour la clarté
    private void envoyerEmailsAuxManagers(Employe emp, LocalTime seuil) {
        if (emp.getManagers() != null) {
            emp.getManagers().forEach(manager -> {
                if (manager.getEmail() != null) {
                    // On passe le seuil transformé en String au service d'email
                    emailService.envoyerAlerteAbsence(
                            manager.getEmail(),
                            emp.getPrenom() + " " + emp.getNom(),
                            seuil.toString()
                    );
                }
            });
        }
    }

    public List<Alerte> getHistoriqueAvance(Long managerId, LocalDate date, AbsenceStatus type) {
        if (date != null && type != null) {
            return alerteRepo.findByManagerIdAndDateAbsenceAndType(managerId, date, type);
        } else if (date != null) {
            return alerteRepo.findByManagerIdAndDateAbsence(managerId, date);
        } else if (type != null) {
            return alerteRepo.findByManagerAndOptionalType(managerId, type);
        } else {
            return alerteRepo.findAllByManagerId(managerId);
        }
    }

    // Méthode de mapping d'une entité Alerte vers un DTO enrichi pour RH
    private AlerteRhDTO mapToDTO(Alerte alerte) {
        AlerteRhDTO dto = new AlerteRhDTO();
        dto.setId(alerte.getId());
        dto.setDateAbsence(alerte.getDateAbsence());
        dto.setType(alerte.getType().name());
        dto.setMotifAutomatique(alerte.getMotifAutomatique());
        dto.setJustificationManager(alerte.getJustificationManager());
        dto.setEstTraitee(alerte.isEstTraitee());

        Employe emp = alerte.getEmploye();
        dto.setEmployePrenom(emp.getPrenom());
        dto.setEmployeNom(emp.getNom());
        dto.setEmployeMatricule(emp.getMatricule());
        dto.setHeurePointageEffectif(alerte.getHeurePointageEffectif());
        dto.setEmployePoste(emp.getPoste() != null ? emp.getPoste().getNom() : "N/A");

        // LOGIQUE DE RÉCUPÉRATION DES MANAGERS (Comme dans StatsService)
        if (emp.getManagers() == null || emp.getManagers().isEmpty()) {
            dto.setNomManagers("Non rattaché");
        } else {
            String noms = emp.getManagers().stream()
                    .map(m -> m.getPrenom() + " " + m.getNom())
                    .collect(Collectors.joining(", "));
            dto.setNomManagers(noms);
        }
        return dto;
    }

    // Méthode principale pour l'historique global RH avec filtres optionnels
    public List<AlerteRhDTO> getHistoriqueGlobalRH(LocalDate debut, LocalDate fin, AbsenceStatus type, Long employeId) {
        // On appelle la nouvelle méthode du repository qui gère tout
        List<Alerte> alertes = alerteRepo.findHistoriqueGlobalRH(employeId, debut, fin, type);

        // On transforme la liste d'entités en DTO (votre code de mapping reste le même)
        return alertes.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    // Méthode pour récupérer toutes les alertes non traitées pour la supervision RH
    public List<AlerteRhDTO> getAllAlertesNonTraiteesRH() {
        return alerteRepo.findByEstTraiteeFalse().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
}