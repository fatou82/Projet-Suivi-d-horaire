package com.fatou82.suivi.suivihoraireapi.dto;

import lombok.Data;

import java.util.Map;

@Data
public class DashboardEmployeDTO {
    private double soldeConges;
    private double heuresSemaine;
    private String statutActuel; // Présent, Absent, En Congé

    // Pour les graphiques et infos
    private Map<String, Double> heuresParJour; // Date -> Heures travaillées
    private String departement;
    private String nomManager;

    // Seuils pour les alertes (venant de la config)
    private String seuilRetard;
    private String seuilAbsence;
    private String heureDebutPrevue;

}