package com.fatou82.suivi.suivihoraireapi.dto;

import lombok.Data;

import java.util.Map;

@Data
public class DashboardManagerDTO {
    private long totalEquipe;
    private long presentsAujourdhui;
    private long alertesATraiter;
    private long demandesCongesEnAttente;

    // Pour la visualisation
    private Map<String, Long> alertesParType;    // Retards vs Absences
    private Map<String, Long> evolutionPresence;
}
