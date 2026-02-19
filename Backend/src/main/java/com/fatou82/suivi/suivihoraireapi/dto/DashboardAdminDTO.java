package com.fatou82.suivi.suivihoraireapi.dto;

import lombok.Data;
import java.util.Map;

@Data
public class DashboardAdminDTO {
    // Les 4 compteurs des cartes (Haut)
    private long totalEmployes;
    private long presentsAujourdhui;
    private long employesEnPause;
    private long totalAlertesJour;

    // Graphique Linéaire : Flux de présence (7 derniers jours)
    private Map<String, Long> fluxPresenceSemaine;

    // Graphique Camembert : Répartition des employés par statut actuel
    private Map<String, Long> repartitionStatuts;
}