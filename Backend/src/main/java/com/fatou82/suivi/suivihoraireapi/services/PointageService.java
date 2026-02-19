package com.fatou82.suivi.suivihoraireapi.services;

import com.fatou82.suivi.suivihoraireapi.entities.Pointage;
import com.fatou82.suivi.suivihoraireapi.entities.Employe;
import com.fatou82.suivi.suivihoraireapi.enums.PointageType;
import com.fatou82.suivi.suivihoraireapi.repositories.PointageRepository;
import com.fatou82.suivi.suivihoraireapi.annotations.LogAction;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PointageService {

    private final PointageRepository pointageRepository;
    private final ConfigurationService configService;

    // --- MÉTHODE PRINCIPALE ---

    @Transactional
    @LogAction(actionType = "POINTAGE", entite = "Pointage")
    public Pointage effectuerPointage(Employe employe, PointageType type) {
        LocalDateTime maintenant = LocalDateTime.now();
        String jourCle = getJourCle(maintenant);

        // 1. Vérifier si le jour est travaillé
        if (!isJourTravaille(jourCle)) {
            throw new RuntimeException("Pointage impossible : Aujourd'hui est un jour de repos.");
        }

        // 2. Validations selon le type
        if (type == PointageType.DEBUT_PAUSE || type == PointageType.FIN_PAUSE) {
            validerPlagePause(maintenant.toLocalTime());
        }

        Pointage pointage = new Pointage();
        pointage.setEmploye(employe);
        pointage.setHeurePointage(maintenant);
        pointage.setTypePointage(type);
        pointage.setSource("WEB_INTERFACE");

        // 3. Logiques de calcul
        if (type == PointageType.ENTREE) {
            gererLogiqueEntree(pointage, maintenant.toLocalTime(), jourCle);
        } else if (type == PointageType.FIN_PAUSE) {
            calculerDuree(pointage, employe, maintenant, PointageType.DEBUT_PAUSE);
        } else if (type == PointageType.SORTIE) {
            calculerDuree(pointage, employe, maintenant, PointageType.ENTREE);
        }

        return pointageRepository.save(pointage);
    }

    // --- LOGIQUES DE CALCUL ET VALIDATION ---

    private void gererLogiqueEntree(Pointage pointage, LocalTime heureActuelle, String jourCle) {
        LocalTime limiteRetard = getLocalTimeConfig("SEUIL_RETARD", "08:15");
        LocalTime seuilAbsence = getLocalTimeConfig("HEURE_LIMITE_ABSENCE", "10:00");

        if (heureActuelle.isAfter(seuilAbsence)) {
            throw new RuntimeException("Pointage impossible : Limite d'absence (" + seuilAbsence + ") dépassée.");
        }

        if (heureActuelle.isAfter(limiteRetard)) {
            pointage.setEnRetard(true);
        }
    }

    private void calculerDuree(Pointage pointageActuel, Employe employe, LocalDateTime heureFin, PointageType typeRecherche) {
        pointageActuel.setDureeTotale(0.0f);
        pointageActuel.setHeuresSupplementaires(0.0f);

        LocalDateTime debutJour = heureFin.toLocalDate().atStartOfDay();
        List<Pointage> pointages = pointageRepository.findByEmployeAndDateRange(employe.getId(), debutJour, heureFin);

        Optional<Pointage> pRef = pointages.stream()
                .filter(p -> p.getTypePointage() == typeRecherche)
                .findFirst();

        if (pointageActuel.getTypePointage() == PointageType.SORTIE && pRef.isPresent()) {
            // Durée de présence réelle
            long minutesTotales = Duration.between(pRef.get().getHeurePointage(), heureFin).toMinutes();
            pointageActuel.setDureeTotale(minutesTotales / 60.0f);

            // Calcul des heures supplémentaires (Matin avant début + Soir après fin)
            String jourCle = getJourCle(heureFin);
            LocalTime debutPrevu = getLocalTimeConfig(jourCle + "_DEBUT", "08:00");
            LocalTime finPrevue = getLocalTimeConfig(jourCle + "_FIN", "17:00");

            long supMatin = 0;
            if (pRef.get().getHeurePointage().toLocalTime().isBefore(debutPrevu)) {
                supMatin = Duration.between(pRef.get().getHeurePointage().toLocalTime(), debutPrevu).toMinutes();
            }

            long supSoir = 0;
            if (heureFin.toLocalTime().isAfter(finPrevue)) {
                supSoir = Duration.between(finPrevue, heureFin.toLocalTime()).toMinutes();
            }

            long totalSup = supMatin + supSoir;
            int seuilDeclenchement = getIntConfig("MIN_HEURE_SUPP", 30);

            if (totalSup >= seuilDeclenchement) {
                pointageActuel.setHeuresSupplementaires(totalSup / 60.0f);
            }
        } else if (pRef.isPresent()) {
            // Calcul durée pour pause
            Duration duration = Duration.between(pRef.get().getHeurePointage(), heureFin);
            pointageActuel.setDureeTotale(duration.toMinutes() / 60.0f);
        }
    }

    // --- FONCTIONS UTILITAIRES DE CONFIGURATION (HELPERS) ---

    /**
     * Récupère une configuration de type LocalTime
     */
    private LocalTime getLocalTimeConfig(String cle, String valeurDefaut) {
        String valeur = configService.findByKey(cle).map(c -> c.getValeur()).orElse(valeurDefaut);
        return LocalTime.parse(valeur);
    }

    /**
     * Récupère une configuration de type Integer
     */
    private int getIntConfig(String cle, int valeurDefaut) {
        return configService.findByKey(cle)
                .map(c -> Integer.parseInt(c.getValeur()))
                .orElse(valeurDefaut);
    }

    /**
     * Vérifie si le jour est actif
     */
    private boolean isJourTravaille(String jourCle) {
        return configService.findByKey(jourCle + "_ACTIF")
                .map(c -> "true".equalsIgnoreCase(c.getValeur()))
                .orElse(false);
    }

    /**
     * Génère la clé du jour en majuscule (ex: LUNDI)
     */
    private String getJourCle(LocalDateTime date) {
        return date.toLocalDate().getDayOfWeek()
                .getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.FRENCH)
                .toUpperCase();
    }

    private void validerPlagePause(LocalTime heureActuelle) {
        LocalTime debutPause = getLocalTimeConfig("PAUSE_DEBUT_AUTORISE", "12:00");
        LocalTime finPause = getLocalTimeConfig("PAUSE_FIN_AUTORISE", "14:00");

        if (heureActuelle.isBefore(debutPause) || heureActuelle.isAfter(finPause)) {
            throw new RuntimeException("La pause n'est autorisée qu'entre " + debutPause + " et " + finPause);
        }
    }

    public List<Pointage> getPointagesEmploye(Long employeId, LocalDateTime start, LocalDateTime end) {
        if (start != null && end != null) {
            return pointageRepository.findByEmployeAndDateRange(employeId, start, end);
        }
        return pointageRepository.findByEmployeIdOrderByHeurePointageDesc(employeId);
    }
}