package com.fatou82.suivi.suivihoraireapi.dto;

import lombok.Data;
import java.util.Map;

@Data
public class DashboardRhDTO {
    private long totalEmployes;
    private long presentsAujourdhui;
    private long enCongeAujourdhui;
    private long alertesNonTraitees;

    private double tauxAbsenteismeMensuel;
    private long congesAnnulesMois;

    // Noms clairs pour le Front-end
    private Map<String, Long> repartitionParType;   // Pour le Pie Chart (ex: Annuel, Maladie)
    private Map<String, Long> repartitionParStatut; // Pour le Bar Chart (ex: VALIDEE, REFUSEE)
}