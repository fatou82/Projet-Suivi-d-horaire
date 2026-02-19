package com.fatou82.suivi.suivihoraireapi.services;

import com.fatou82.suivi.suivihoraireapi.dto.DashboardAdminDTO;
import com.fatou82.suivi.suivihoraireapi.dto.DashboardEmployeDTO;
import com.fatou82.suivi.suivihoraireapi.dto.DashboardManagerDTO;
import com.fatou82.suivi.suivihoraireapi.dto.DashboardRhDTO;
import com.fatou82.suivi.suivihoraireapi.entities.Alerte;
import com.fatou82.suivi.suivihoraireapi.entities.Employe;
import com.fatou82.suivi.suivihoraireapi.entities.Pointage;
import com.fatou82.suivi.suivihoraireapi.entities.RegleConfiguration;
import com.fatou82.suivi.suivihoraireapi.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StatsService {
    private final EmployeRepository employeRepo;
    private final PointageRepository pointageRepo;
    private final CongeEffectifRepository congeRepo;
    private final AlerteRepository alerteRepo;
    private final DemandeCongeRepository demandeRepo;
    private final RegleConfigurationRepository regleRepo;

    // Méthode pour le dashboard RH (Global)
    public DashboardRhDTO getStatsRH() {
        LocalDate hoy = LocalDate.now();
        LocalDate debutMois = hoy.withDayOfMonth(1);
        DashboardRhDTO dto = new DashboardRhDTO();

        // 1. Compteurs de base
        long totalActif = employeRepo.countByActifTrue();
        dto.setTotalEmployes(totalActif);

        // Stats du jour
        dto.setPresentsAujourdhui(pointageRepo.countByDate(hoy.atStartOfDay(), hoy.atTime(23, 59)));
        dto.setEnCongeAujourdhui(congeRepo.countByDateConge(hoy));
        dto.setAlertesNonTraitees(alerteRepo.countByEstTraiteeFalse());

        // 2. Calcul du taux d'absentéisme (Normalisé sur 100%)
        long nbAbsencesInjustifiees = alerteRepo.countAbsencesInjustifieesMois(debutMois, hoy);

        // Calculer le nombre de jours ouvrés écoulés dans le mois pour le potentiel
        long joursOuvresEcoules = countBusinessDaysBetween(debutMois, hoy);

        if (totalActif > 0 && joursOuvresEcoules > 0) {
            // Formule : Absences / (Employés * Jours travaillables)
            long totalJoursTheoriques = totalActif * joursOuvresEcoules;
            double calcul = ((double) nbAbsencesInjustifiees / totalJoursTheoriques) * 100.0;

            // Arrondi à une décimale et plafonné à 100%
            double tauxFinal = Math.min(100.0, Math.round(calcul * 10.0) / 10.0);
            dto.setTauxAbsenteismeMensuel(tauxFinal);
        } else {
            dto.setTauxAbsenteismeMensuel(0.0);
        }

        // 3. Indicateurs d'impact et répartitions
        dto.setCongesAnnulesMois(demandeRepo.countAnnulationsMois(debutMois, hoy));

        // Répartition par TYPE de congé (Pie Chart)
        List<Object[]> types = congeRepo.getRepartitionParType();
        Map<String, Long> mapType = new HashMap<>();
        for (Object[] obj : types) {
            mapType.put((String) obj[0], (Long) obj[1]);
        }
        dto.setRepartitionParType(mapType);

        // Répartition par STATUT de demande (Bar Chart)
        List<Object[]> statuts = demandeRepo.getRepartitionParStatut();
        Map<String, Long> mapStatut = new HashMap<>();
        for (Object[] obj : statuts) {
            mapStatut.put(obj[0].toString(), (Long) obj[1]);
        }
        dto.setRepartitionParStatut(mapStatut);

        return dto;
    }

    /**
     * Calcule le nombre de jours ouvrés (Lundi à Vendredi) entre deux dates incluses.
     */
    private long countBusinessDaysBetween(LocalDate start, LocalDate end) {
        return start.datesUntil(end.plusDays(1))
                .filter(d -> {
                    String jour = d.getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.FRENCH).toUpperCase();
                    return regleRepo.findByNomCle(jour + "_ACTIF")
                            .map(c -> "true".equalsIgnoreCase(c.getValeur()))
                            .orElse(false);
                })
                .count();
    }

    // Méthode pour le dashboard Manager (Global + par période)
    public DashboardManagerDTO getStatsManager(Long managerId, LocalDate start, LocalDate end) {
        DashboardManagerDTO dto = new DashboardManagerDTO();

        // 1. Total équipe (ne change pas avec la date)
        dto.setTotalEquipe(employeRepo.countByManagerId(managerId));

        // 2. Présents sur la période
        dto.setPresentsAujourdhui(pointageRepo.countPresentsParEquipe(
                managerId, start.atStartOfDay(), end.atTime(23, 59)));

        // 3. Alertes sur la période
        List<Object[]> alertes = alerteRepo.getRepartitionTotaleAlertesManager(managerId, start, end);
        Map<String, Long> mapAlertes = new HashMap<>();
        long totalAlertes = 0;
        for (Object[] obj : alertes) {
            mapAlertes.put(obj[0].toString(), (Long) obj[1]);
            totalAlertes += (Long) obj[1];
        }
        dto.setAlertesParType(mapAlertes);
        dto.setAlertesATraiter(totalAlertes);

        // 4. Demandes de congés (sur la période de création)
        dto.setDemandesCongesEnAttente(demandeRepo.countEnAttenteManagerParPeriode(managerId, start, end));

        List<Object[]> presenceData = pointageRepo.getEvolutionPresenceEquipe(
                managerId, start.atStartOfDay(), end.atTime(23, 59));

        Map<String, Long> evolution = new LinkedHashMap<>(); // LinkedHashMap pour garder l'ordre des dates
        for (Object[] obj : presenceData) {
            evolution.put(obj[0].toString(), (Long) obj[1]);
        }
        dto.setEvolutionPresence(evolution);
        return dto;
    }

    // Méthode pour le dashboard Employé (Global + par période)
    public DashboardEmployeDTO getStatsEmploye(Long employeId) {
        DashboardEmployeDTO dto = new DashboardEmployeDTO();
        Employe emp = employeRepo.findById(employeId).orElseThrow();
        LocalDate hoy = LocalDate.now();
        String jourCle = hoy.getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.FRENCH).toUpperCase();

        // 1. Récupération des seuils (Système Clé/Valeur)
        List<RegleConfiguration> configs = regleRepo.findAll();

        // On cherche les valeurs par leurs clés spécifiques
        String seuilRetard = configs.stream()
                .filter(c -> "SEUIL_RETARD".equals(c.getNomCle()))
                .map(RegleConfiguration::getValeur)
                .findFirst().orElse("08:00");

        String seuilAbsence = configs.stream()
                .filter(c -> "HEURE_LIMITE_ABSENCE".equals(c.getNomCle()))
                .map(RegleConfiguration::getValeur)
                .findFirst().orElse("10:00");

        String heureDebutDuJour = regleRepo.findByNomCle(jourCle + "_DEBUT")
                .map(RegleConfiguration::getValeur).orElse("08:00");

        dto.setSeuilRetard(seuilRetard);
        dto.setSeuilAbsence(seuilAbsence);
        dto.setHeureDebutPrevue(heureDebutDuJour);

        // 2. Reste des informations (Heures réelles, Statut, etc.)
        dto.setSoldeConges(emp.getSoldeConge());
        dto.setDepartement(emp.getPoste() != null ? emp.getPoste().getNom() : "N/A");

        // RÉCUPÉRATION DE TOUS LES MANAGERS
        List<String> managers = employeRepo.findManagerNamesByEmployeId(employeId);
        if (managers.isEmpty()) {
            dto.setNomManager("Aucun");
        } else {
            // String.join va coller les noms avec une virgule entre eux
            dto.setNomManager(String.join(", ", managers));
        }

        // 4. Détermination du statut actuel (Aujourd'hui)
        boolean enConge = congeRepo.existsByEmployeIdAndDateConge(employeId, hoy);
        Optional<Pointage> entreeHoy = pointageRepo.findPointageEntree(employeId, hoy.atStartOfDay(), hoy.atTime(23, 59));

        // On récupère l'alerte générée par le scan automatique pour aujourd'hui
        Optional<Alerte> alerteHoy = alerteRepo.findByEmployeIdAndDateAbsence(employeId, hoy)
                .stream()
                .findFirst();

        if (enConge) {
            dto.setStatutActuel("En Congé");
        } else if (entreeHoy.isPresent()) {
            dto.setStatutActuel("Présent");
        } else if (alerteHoy.isPresent()) {
            // C'est ici que la magie opère : on utilise le type d'alerte réel
            String typeAlerte = alerteHoy.get().getType().toString();
            if ("ABSENCE_NON_JUSTIFIEE".equals(typeAlerte)) {
                dto.setStatutActuel("Absent");
            } else if ("RETARD".equals(typeAlerte)) {
                dto.setStatutActuel("En retard");
            }
        } else {
            dto.setStatutActuel("Attendu");
        }

        // 5. Calcul des heures réelles (7 derniers jours glissants)
        Map<String, Double> graph = new LinkedHashMap<>();
        double cumulSemaine = 0;

        for (int i = 6; i >= 0; i--) {
            LocalDate jour = hoy.minusDays(i);
            LocalDateTime debutJour = jour.atStartOfDay();
            LocalDateTime finJour = jour.atTime(23, 59);

            List<Pointage> pointagesDuJour = pointageRepo.findByEmployeAndDateRange(employeId, debutJour, finJour);
            double heures = calculerHeuresJournalieres(pointagesDuJour);

            graph.put(jour.toString(), heures);
            cumulSemaine += heures;
        }

        dto.setHeuresParJour(graph);
        dto.setHeuresSemaine(Math.round(cumulSemaine * 100.0) / 100.0); // Arrondi à 2 décimales pour la précision

        return dto;
    }

    // Méthode utilitaire pour calculer les heures à partir des pointages d'une journée
    private double calculerHeuresJournalieres(List<Pointage> pointages) {
        if (pointages == null || pointages.size() < 2) return 0.0;

        // Tri chronologique obligatoire pour le calcul des paires
        pointages.sort(Comparator.comparing(Pointage::getHeurePointage));

        long minutesTotales = 0;
        Pointage dernierEntree = null;

        for (Pointage p : pointages) {
            // .name() ou .toString() pour comparer l'Enum proprement
            String type = p.getTypePointage().toString();

            if ("ENTREE".equalsIgnoreCase(type)) {
                dernierEntree = p;
            } else if ("SORTIE".equalsIgnoreCase(type) && dernierEntree != null) {
                minutesTotales += ChronoUnit.MINUTES.between(dernierEntree.getHeurePointage(), p.getHeurePointage());
                dernierEntree = null; // On réinitialise pour la paire suivante
            }
        }

        return Math.round((minutesTotales / 60.0) * 100.0) / 100.0;
    }

    // Méthode pour le dashboard Admin (Global)
    public DashboardAdminDTO getStatsAdminGlobal() {
        LocalDate hoy = LocalDate.now();
        DashboardAdminDTO dto = new DashboardAdminDTO();

        // 1. Calcul des compteurs de base
        dto.setTotalEmployes(employeRepo.countByActifTrue());
        dto.setPresentsAujourdhui(pointageRepo.countByDate(hoy.atStartOfDay(), hoy.atTime(23, 59)));
        dto.setTotalAlertesJour(alerteRepo.countByDateAbsence(hoy));

        // Exemple : compter ceux qui ont débuté une pause mais pas encore repris
        // (Optionnel selon tes repositories)
        dto.setEmployesEnPause(pointageRepo.countEmployesEnPauseActuellement(hoy.atStartOfDay()));

        // 2. Flux de présence sur 7 jours (Pour le Line Chart)
        Map<String, Long> flux = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate jour = hoy.minusDays(i);
            long nbPresents = pointageRepo.countByDate(jour.atStartOfDay(), jour.atTime(23, 59));
            String label = jour.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT, Locale.FRENCH);
            flux.put(label, nbPresents);
        }
        dto.setFluxPresenceSemaine(flux);

        // 3. Répartition des statuts (Pour le Pie Chart)
        // On peut classer par : Présents, Absents, En Congé
        Map<String, Long> statuts = new HashMap<>();
        statuts.put("Présents", dto.getPresentsAujourdhui());
        statuts.put("En Congé", congeRepo.countByDateConge(hoy));
        statuts.put("Absents/Attendu", dto.getTotalEmployes() - dto.getPresentsAujourdhui() - statuts.get("En Congé"));

        dto.setRepartitionStatuts(statuts);

        return dto;
    }
}