package com.fatou82.suivi.suivihoraireapi.controllers;

import com.fatou82.suivi.suivihoraireapi.dto.DashboardAdminDTO;
import com.fatou82.suivi.suivihoraireapi.dto.DashboardEmployeDTO;
import com.fatou82.suivi.suivihoraireapi.dto.DashboardManagerDTO;
import com.fatou82.suivi.suivihoraireapi.dto.DashboardRhDTO;
import com.fatou82.suivi.suivihoraireapi.services.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
@Tag(name = "Statistiques et tableaux de bord", description = "Endpoints pour récupérer les statistiques et les données de tableau de bord pour les RH, managers, employés et administrateurs.")
public class StatsController {

    private final StatsService statsService;

    @Operation(summary = "Récupérer les statistiques globales pour les RH",
            description = "Retourne un ensemble de statistiques globales pour les RH, incluant les taux d'absentéisme, les tendances d'absence, et d'autres indicateurs clés.")
    @GetMapping("/summary")
    public ResponseEntity<DashboardRhDTO> getRhDashboardSummary() {
        return ResponseEntity.ok(statsService.getStatsRH());
    }

    @Operation(summary = "Récupérer les statistiques pour un manager spécifique",
            description = "Retourne les statistiques détaillées pour un manager donné, incluant les taux d'absentéisme de son équipe, les tendances d'absence, et d'autres indicateurs pertinents. " +
                          "Les paramètres de date sont optionnels et permettent de filtrer les données sur une période spécifique.")
    @GetMapping("/manager/{managerId}")
    public ResponseEntity<DashboardManagerDTO> getManagerStats(
            @PathVariable Long managerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {

        // Par défaut : aujourd'hui
        LocalDate start = (debut != null) ? debut : LocalDate.now();
        LocalDate end = (fin != null) ? fin : LocalDate.now();

        return ResponseEntity.ok(statsService.getStatsManager(managerId, start, end));
    }

    @Operation(summary = "Récupérer les statistiques pour un employé spécifique",
            description = "Retourne les statistiques détaillées pour un employé donné, incluant son taux d'absentéisme, les types d'absence, et d'autres indicateurs pertinents.")
    @GetMapping("/employe/{id}")
    public ResponseEntity<DashboardEmployeDTO> getEmployeStats(@PathVariable Long id) {
        return ResponseEntity.ok(statsService.getStatsEmploye(id));
    }

    @Operation(summary = "Récupérer les statistiques globales pour l'Admin",
            description = "Retourne un ensemble de statistiques globales pour l'administrateur, incluant les taux d'absentéisme globaux, les tendances d'absence à l'échelle de l'entreprise, et d'autres indicateurs clés pour la gestion globale des ressources humaines.")
    @GetMapping("/admin")
    public ResponseEntity<DashboardAdminDTO> getAdminStats() {
        return ResponseEntity.ok(statsService.getStatsAdminGlobal());
    }
}