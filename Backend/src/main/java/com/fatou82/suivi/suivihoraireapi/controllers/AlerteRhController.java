package com.fatou82.suivi.suivihoraireapi.controllers;

import com.fatou82.suivi.suivihoraireapi.dto.AlerteRhDTO;
import com.fatou82.suivi.suivihoraireapi.entities.Alerte;
import com.fatou82.suivi.suivihoraireapi.enums.AbsenceStatus;
import com.fatou82.suivi.suivihoraireapi.services.AlerteAutomatiqueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rh/alertes") // Route spécifique RH
@RequiredArgsConstructor
@Tag(name = "Gestion des alertes pour les RH", description = "Endpoints pour que les RH puissent superviser et gérer les alertes d'absence.")
public class AlerteRhController {

    private final AlerteAutomatiqueService alerteService;

    @Operation(summary = "Obtenir les alertes à superviser pour les RH",
               description = "Retourne uniquement les alertes non traitées (en attente d'arbitrage) pour que les RH puissent les superviser.")
    @GetMapping("/supervision")
    public ResponseEntity<List<AlerteRhDTO>> getAlertesPourSupervision() {
        return ResponseEntity.ok(alerteService.getAllAlertesNonTraiteesRH());
    }

    @Operation(summary = "Obtenir l'historique complet des alertes avec filtres avancés pour les RH",
               description = "Retourne l'historique des alertes pour les RH avec la possibilité de filtrer par date et/ou type d'absence.")
    @GetMapping("/historique-global")
    public ResponseEntity<List<AlerteRhDTO>> getHistoriqueRH(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
            @RequestParam(required = false) AbsenceStatus type,
            @RequestParam(required = false) Long employeId) {

        return ResponseEntity.ok(alerteService.getHistoriqueGlobalRH(debut, fin, type, employeId));
    }

    @Operation(summary = "Forcer un scan global des données d'absence pour les RH",
               description = "Permet aux RH de déclencher manuellement un scan pour détecter les absences non justifiées en temps réel sur l'ensemble de l'entreprise.")
    @PostMapping("/forcer-scan-rh")
    public ResponseEntity<?> forcerScan() {
        alerteService.scanDynamique();
        return ResponseEntity.ok(Map.of("message", "Scan global terminé."));
    }

    @Operation(summary = "Arbitrer une alerte d'absence par la RH",
               description = "Permet aux RH d'arbitrer une alerte en fournissant une justification et en indiquant si l'absence est déductible ou non.")
    @PostMapping("/{alerteId}/arbitrer")
    public ResponseEntity<?> arbitrerParRH(@PathVariable Long alerteId, @RequestBody Map<String, Object> payload) {
        try {
            String justification = (String) payload.get("justification");
            boolean estDeductible = (boolean) payload.get("estDeductible");

            // On réutilise le service existant qui fait déjà tout le travail
            alerteService.arbitrerAbsence(alerteId, justification, estDeductible);

            return ResponseEntity.ok(Map.of("message", "Alerte arbitrée par la RH avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}