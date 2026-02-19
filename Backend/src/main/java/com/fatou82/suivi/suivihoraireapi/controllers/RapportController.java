package com.fatou82.suivi.suivihoraireapi.controllers;

import com.fatou82.suivi.suivihoraireapi.services.RapportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rh/rapport")
@RequiredArgsConstructor
@Tag(name = "Gestion des rapports pour les RH", description = "Endpoints pour que les RH puissent générer et exporter des rapports de paie.")
public class RapportController {

    private final RapportService rapportService;

    @Operation(summary = "Exporter le rapport de paie pour une période donnée",
               description = "Permet aux RH d'exporter le rapport de paie au format PDF ou Excel pour une période spécifiée.")
    @GetMapping("/export/comptabilite")
    public ResponseEntity<byte[]> exportRapport(
            @RequestParam String debut,
            @RequestParam String fin,
            @RequestParam String format) {

        byte[] content;
        String filename;
        MediaType mediaType;

        if ("pdf".equalsIgnoreCase(format)) {
            content = rapportService.genererPdfCompta(debut, fin); // <-- Vérifie si cette ligne ne crash pas
            filename = "rapport_paie.pdf";
            mediaType = MediaType.APPLICATION_PDF;
        } else {
            content = rapportService.genererExcelCompta(debut, fin);
            filename = "rapport_paie.xlsx";
            mediaType = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(mediaType)
                .body(content);
    }

}