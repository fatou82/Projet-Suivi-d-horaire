package com.fatou82.suivi.suivihoraireapi.dto;

import com.fatou82.suivi.suivihoraireapi.enums.DemandeStatus;
import lombok.Data;
import java.time.LocalDate;

@Data
public class DemandeCongeDTO {
    private Long id;
    private Long employeId;
    private Long typeCongeId;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String motif;
    private DemandeStatus statut;
    private LocalDate dateDemande;
    private Boolean approuveParManager;
    private Boolean approuveParRH;
    private String employeNomComplet;
    private String typeCongeNom;
}