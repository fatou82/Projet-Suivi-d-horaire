package com.fatou82.suivi.suivihoraireapi.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class AlerteRhDTO {
    private Long id;
    private LocalDate dateAbsence;
    private String type;
    private String motifAutomatique;
    private String justificationManager;
    private boolean estTraitee;
    // Infos employe enrichies
    private String employePrenom;
    private String employeNom;
    private String employeMatricule;
    private String employePoste;
    private String nomManagers;
    private String heurePointageEffectif;
}
