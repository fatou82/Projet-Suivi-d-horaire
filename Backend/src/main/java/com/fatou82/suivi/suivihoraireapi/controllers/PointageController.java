package com.fatou82.suivi.suivihoraireapi.controllers;

import com.fatou82.suivi.suivihoraireapi.dto.PointageRequest;
import com.fatou82.suivi.suivihoraireapi.entities.Employe;
import com.fatou82.suivi.suivihoraireapi.entities.Pointage;
import com.fatou82.suivi.suivihoraireapi.repositories.AlerteRepository;
import com.fatou82.suivi.suivihoraireapi.repositories.EmployeRepository;
import com.fatou82.suivi.suivihoraireapi.services.ConfigurationService;
import com.fatou82.suivi.suivihoraireapi.services.PointageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pointages")
@RequiredArgsConstructor
@Tag(name = "Gestion des pointages", description = "Endpoints pour la gestion des pointages des employés.")
public class PointageController {

    private final PointageService pointageService;
    private final EmployeRepository employeRepository;
    private final ConfigurationService configService;
    private final AlerteRepository alerteRepo;

    @Operation(summary = "Effectuer un pointage (entrée, sortie, début pause, fin pause)",
               description = "Permet à un employé d'effectuer un pointage en spécifiant son ID et le type de pointage.")
    @PostMapping("/pointer")
    public ResponseEntity<Pointage> pointer(@RequestBody PointageRequest request) {
        Employe employe = employeRepository.findById(request.getEmployeId())
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        return ResponseEntity.ok(pointageService.effectuerPointage(employe, request.getType()));
    }

    @Operation(summary = "Obtenir l'historique des pointages de l'employé",
               description = "Retourne l'historique des pointages pour un employé donné, avec une option de filtrage par date.")
    @GetMapping("/mon-historique")
    public ResponseEntity<List<Pointage>> getMonHistorique(
            @RequestParam Long employeId,
            @RequestParam(required = false) String date) {

        LocalDateTime start = null;
        LocalDateTime end = null;

        if (date != null && !date.isEmpty()) {
            LocalDate d = LocalDate.parse(date);
            start = d.atStartOfDay();
            end = d.atTime(LocalTime.MAX);
        }

        return ResponseEntity.ok(pointageService.getPointagesEmploye(employeId, start, end));
    }

    @Operation(summary = "Obtenir les règles horaires",
               description = "Retourne les règles horaires configurées telles que les heures de début.")
    @GetMapping("/regles")
    public ResponseEntity<Map<String, String>> getReglesHoraires() {
        Map<String, String> regles = new HashMap<>();
        String jourCle = LocalDate.now().getDayOfWeek()
                .getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.FRENCH)
                .toUpperCase();

        regles.put("debut", configService.findByKey(jourCle + "_DEBUT").map(c -> c.getValeur()).orElse("08:00"));
        regles.put("fin", configService.findByKey(jourCle + "_FIN").map(c -> c.getValeur()).orElse("17:00"));
        regles.put("seuilRetard", configService.findByKey("SEUIL_RETARD").map(c -> c.getValeur()).orElse("08:15"));
        regles.put("seuilAbsence", configService.findByKey("HEURE_LIMITE_ABSENCE").map(c -> c.getValeur()).orElse("10:00"));
        regles.put("dureeStandard", configService.findByKey("HORAIRE_DUREE_JOURNALIERE").map(c -> c.getValeur()).orElse("8"));
        regles.put("pauseDebutAutorise", configService.findByKey("PAUSE_DEBUT_AUTORISE").map(c -> c.getValeur()).orElse("12:00"));
        regles.put("pauseFinAutorise", configService.findByKey("PAUSE_FIN_AUTORISE").map(c -> c.getValeur()).orElse("14:00"));

        return ResponseEntity.ok(regles);
    }

    @Operation(summary = "Récupérer l'alerte actuelle de l'employé pour aujourd'hui")
    @GetMapping("/mon-alerte-actuelle/{employeId}")
    public ResponseEntity<?> getMaSituationActuelle(@PathVariable Long employeId) {
        LocalDate hoy = LocalDate.now();
        // On cherche si le scan a déjà généré une alerte (Retard ou Absence)
        return alerteRepo.findByEmployeIdAndDateAbsence(employeId, hoy)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }
}