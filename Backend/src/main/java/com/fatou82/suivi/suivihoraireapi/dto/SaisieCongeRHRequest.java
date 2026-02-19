package com.fatou82.suivi.suivihoraireapi.dto;

import java.time.LocalDate;

public record SaisieCongeRHRequest(
        Long employeId,
        Long typeCongeId,
        LocalDate dateDebut,
        LocalDate dateFin,
        String motif
) {}