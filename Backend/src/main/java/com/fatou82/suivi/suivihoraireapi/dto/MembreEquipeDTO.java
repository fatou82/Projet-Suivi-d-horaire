package com.fatou82.suivi.suivihoraireapi.dto;

import lombok.Data;

@Data
public class MembreEquipeDTO {
    private Long id;
    private String nomComplet;
    private String poste;
    private String email;
    private String Matricule;
    private String statutAujourdhui; // ex: "PRÉSENT", "ABSENT", "EN_RETARD", "EN_CONGÉ"
    private String heureArrivee;    // ex: "08:15"
    private int nbRetardsMois;
}
