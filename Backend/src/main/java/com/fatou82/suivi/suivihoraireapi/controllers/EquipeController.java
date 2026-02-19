package com.fatou82.suivi.suivihoraireapi.controllers;

import com.fatou82.suivi.suivihoraireapi.dto.EmployeDTO;
import com.fatou82.suivi.suivihoraireapi.dto.MembreEquipeDTO;
import com.fatou82.suivi.suivihoraireapi.entities.Employe;
import com.fatou82.suivi.suivihoraireapi.mapper.EmployeMapper;
import com.fatou82.suivi.suivihoraireapi.services.EquipeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rh/equipes")
@RequiredArgsConstructor
@Tag(name= "Gestion des équipes", description = "Endpoints pour la gestion des équipes et des affectations des employés.")
public class EquipeController {

    private final EquipeService equipeService;
    private final EmployeMapper employeMapper;

    @Operation(summary = "Lister tous les managers",
               description = "Retourne une liste de tous les employés qui sont des managers.")
    @GetMapping("/managers")
    public ResponseEntity<List<EmployeDTO>> listManagers() {
        List<Employe> managers = equipeService.getManagers();
        return ResponseEntity.ok(employeMapper.toDtoList(managers));
    }

    @Operation(summary = "Lister les employés sans équipe",
               description = "Retourne une liste de tous les employés qui ne sont affectés à aucune équipe.")
    @GetMapping("/disponibles")
    public ResponseEntity<List<EmployeDTO>> listEmployesDisponibles() {
        List<Employe> dispos = equipeService.getEmployesSansEquipe();
        return ResponseEntity.ok(employeMapper.toDtoList(dispos));
    }

    @Operation(summary = "Ajouter des membres à une équipe",
               description = "Permet d'affecter une liste d'employés à l'équipe d'un manager spécifié.")
    @PostMapping("/{managerId}/add-membres")
    public ResponseEntity<?> ajouterMembres(
            @PathVariable Long managerId,
            @RequestBody List<Long> ids,
            @RequestParam(required = false) String nomEquipe) { // Ajoute @RequestParam ici
        try {
            equipeService.affecterAEquipe(managerId, ids, nomEquipe);
            return ResponseEntity.ok().body(Map.of("message", "Équipe mise à jour avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Lister les managers avec équipe active",
               description = "Retourne une liste des managers qui ont au moins un membre dans leur équipe.")
    @GetMapping("/actifs")
    public ResponseEntity<List<EmployeDTO>> listManagersActifs() {
        List<Employe> managers = equipeService.getManagersAyantUneEquipe();
        return ResponseEntity.ok(employeMapper.toDtoList(managers));
    }

    @Operation(summary = "Retirer un membre d'une équipe spécifique",
            description = "Supprime le lien entre un manager et un employé sans affecter ses autres équipes.")
    @DeleteMapping("/{managerId}/membres/{employeId}")
    public ResponseEntity<?> retirerMembre(@PathVariable Long managerId, @PathVariable Long employeId) {
        try {
            equipeService.retirerDeLEquipe(managerId, employeId);
            return ResponseEntity.ok().body(Map.of("message", "Membre retiré de l'équipe avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Lister les membres d'une équipe",
            description = "Récupère tous les employés rattachés à un manager donné.")
    @GetMapping("/{managerId}/membres")
    public ResponseEntity<List<EmployeDTO>> getMembresEquipe(@PathVariable Long managerId) {
        // Utilise la méthode findByManagerId que tu as corrigée dans le Repository
        List<Employe> membres = equipeService.getMembresParManager(managerId);
        return ResponseEntity.ok(employeMapper.toDtoList(membres));
    }

    @Operation(summary = "Renommer une équipe",
            description = "Permet de changer le nom de l'équipe gérée par un manager.")
    @PutMapping("/{managerId}/renommer")
    public ResponseEntity<?> renommer(@PathVariable Long managerId, @RequestParam String nouveauNom) {
        try {
            equipeService.renommerEquipe(managerId, nouveauNom);
            return ResponseEntity.ok().body(Map.of("message", "Le nom de l'équipe a été mis à jour"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/mon-equipe/{managerId}")
    public ResponseEntity<List<MembreEquipeDTO>> getMaMaEquipe(@PathVariable Long managerId) {
        return ResponseEntity.ok(equipeService.getTableauBordEquipe(managerId));
    }

}