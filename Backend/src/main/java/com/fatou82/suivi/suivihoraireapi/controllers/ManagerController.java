package com.fatou82.suivi.suivihoraireapi.controllers;

import com.fatou82.suivi.suivihoraireapi.dto.DemandeCongeDTO;
import com.fatou82.suivi.suivihoraireapi.entities.DemandeConge;
import com.fatou82.suivi.suivihoraireapi.mapper.DemandeCongeMapper;
import com.fatou82.suivi.suivihoraireapi.services.DemandeCongeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager/demandes")
@RequiredArgsConstructor
@Tag(name = "Gestion des demandes de congé pour les managers", description = "Endpoints pour que les managers puissent gérer les demandes de congé de leur équipe.")
public class ManagerController {

    private final DemandeCongeService demandeService;
    private final DemandeCongeMapper demandeMapper; // Si tu as un mapper pour les DTO

    @Operation(summary = "Obtenir les demandes de congé de l'équipe du manager",
               description = "Retourne la liste des demandes de congé soumises par les membres de l'équipe du manager, avec leurs statuts actuels.")
    @GetMapping("/equipe/{managerId}")
    public ResponseEntity<List<DemandeCongeDTO>> getEquipeDemandes(@PathVariable Long managerId) {
        List<DemandeConge> demandes = demandeService.getDemandesPourMonEquipe(managerId);
        // On transforme la liste d'entités en liste de DTOs simples
        return ResponseEntity.ok(demandeMapper.toDtoList(demandes));
    }

    @Operation(summary = "Valider une demande de congé",
               description = "Permet au manager de valider une demande de congé soumise par un membre de son équipe.")
    @PostMapping("/{demandeId}/valider")
    public ResponseEntity<?> validerDemande(@PathVariable Long demandeId) {
        try {
            demandeService.validerParManager(demandeId);
            return ResponseEntity.ok().body(Map.of("message", "Demande validée par le manager"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Refuser une demande de congé",
               description = "Permet au manager de refuser une demande de congé soumise par un membre de son équipe.")
    @PostMapping("/{demandeId}/refuser")
    public ResponseEntity<?> refuserDemande(@PathVariable Long demandeId) {
        try {
            demandeService.refuserDemande(demandeId);
            return ResponseEntity.ok().body(Map.of("message", "Demande refusée par le manager"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
