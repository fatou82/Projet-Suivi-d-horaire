package com.fatou82.suivi.suivihoraireapi.controllers;

import com.fatou82.suivi.suivihoraireapi.entities.Alerte;
import com.fatou82.suivi.suivihoraireapi.enums.AbsenceStatus;
import com.fatou82.suivi.suivihoraireapi.repositories.AlerteRepository;
import com.fatou82.suivi.suivihoraireapi.services.AlerteAutomatiqueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager/alertes")
@RequiredArgsConstructor
@Tag(name = "Gestion des alertes pour les managers", description = "Endpoints pour que les managers puissent gérer les alertes de leur équipe.")
public class AlerteController {

    private final AlerteAutomatiqueService alerteService;
    private final AlerteRepository alerteRepo;

    @Operation(summary = "Obtenir les alertes à traiter pour le manager",
               description = "Retourne uniquement les alertes non traitées (en attente d'arbitrage) pour l'équipe du manager.")
    @GetMapping("/a-traiter/{managerId}")
    public ResponseEntity<List<Alerte>> getAlertesATraiter(@PathVariable Long managerId) {
        return ResponseEntity.ok(alerteService.getAlertesNonTraitees(managerId));
    }

    @Operation(summary = "Arbitrer une alerte d'absence",
               description = "Permet au manager d'arbitrer une alerte en fournissant une justification et en indiquant si l'absence est déductible ou non.")
    @PostMapping("/{alerteId}/arbitrer")
    public ResponseEntity<?> arbitrer(@PathVariable Long alerteId, @RequestBody Map<String, Object> payload) {
        try {
            String justification = (String) payload.get("justification");
            boolean estDeductible = (boolean) payload.get("estDeductible");
            alerteService.arbitrerAbsence(alerteId, justification, estDeductible);
            return ResponseEntity.ok(Map.of("message", "Alerte arbitrée avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Forcer un scan dynamique des données d'absence",
               description = "Permet au manager de déclencher manuellement un scan pour détecter les absences non justifiées en temps réel.")
    @PostMapping("/forcer-scan")
    public ResponseEntity<?> forcerScan() {
        try {
            alerteService.scanDynamique();
            return ResponseEntity.ok(Map.of("message", "Scan dynamique terminé."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Obtenir l'historique complet des alertes avec filtres avancés",
               description = "Retourne l'historique des alertes pour le manager avec la possibilité de filtrer par date et/ou type d'absence.")
    @GetMapping("/historique/{managerId}")
    public ResponseEntity<List<Alerte>> getHistoriqueComplet(
            @PathVariable Long managerId,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) AbsenceStatus type) {

        LocalDate dateFiltre = (date != null && !date.isEmpty()) ? LocalDate.parse(date) : null;
        return ResponseEntity.ok(alerteService.getHistoriqueAvance(managerId, dateFiltre, type));
    }
}