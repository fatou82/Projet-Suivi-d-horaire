    package com.fatou82.suivi.suivihoraireapi.controllers;

    import com.fatou82.suivi.suivihoraireapi.dto.DemandeCongeDTO;
    import com.fatou82.suivi.suivihoraireapi.dto.SaisieCongeRHRequest;
    import com.fatou82.suivi.suivihoraireapi.entities.DemandeConge;
    import com.fatou82.suivi.suivihoraireapi.services.DemandeCongeService;
    import io.swagger.v3.oas.annotations.Operation;
    import io.swagger.v3.oas.annotations.tags.Tag;
    import lombok.RequiredArgsConstructor;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.*;

    import java.time.LocalDate;
    import java.util.List;
    import java.util.Map;

    @RestController
    @RequestMapping("/api/demandes-conge")
    @RequiredArgsConstructor
    @Tag(name = "Gestion des demandes de congé", description = "Endpoints pour la gestion des demandes de congé des employés.")
    public class DemandeCongeController {

        @Autowired
        private DemandeCongeService demandeCongeService;

        @Operation(summary = "Obtenir l'historique des demandes de congé de l'employé authentifié",
                description = "Retourne toutes les demandes de congé soumises par l'employé connecté.")
        @GetMapping("/mon-historique/{employeId}")
        public ResponseEntity<List<DemandeConge>> getMesDemandes(@PathVariable Long employeId) {
            System.out.println("DEBUG: Appel historique pour employé ID: " + employeId);
            List<DemandeConge> demandes = demandeCongeService.getDemandesParEmploye(employeId);
            System.out.println("DEBUG: Nombre de demandes trouvées: " + demandes.size());
            return ResponseEntity.ok(demandes);
        }

        @Operation(summary = "Créer une nouvelle demande de congé",
                description = "Permet à un employé de soumettre une nouvelle demande de congé.")
        @PostMapping
        public ResponseEntity<?> creer(@RequestBody DemandeCongeDTO dto) {
            try {
                DemandeConge nouvelleDemande = demandeCongeService.creerDemande(dto);
                return ResponseEntity.ok(nouvelleDemande);
            } catch (RuntimeException e) {
                // On renvoie un objet JSON avec une clé "message" pour la cohérence
                return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
            } catch (Exception e) {
                return ResponseEntity.internalServerError().body(Map.of("message", "Erreur serveur"));
            }
        }

        @Operation(summary = "Valider une demande de congé par le manager",
                description = "Permet au manager d'approuver une demande de congé soumise par un employé.")
        @PostMapping("/{id}/valider-manager")
        public ResponseEntity<?> validerManager(@PathVariable Long id) {
            try {
                demandeCongeService.validerParManager(id);
                return ResponseEntity.ok().body(Map.of("message", "Approuvé par le Manager."));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(e.getMessage());
            }
        }

        @Operation(summary = "Valider une demande de congé par le RH",
                description = "Permet au RH de valider définitivement une demande de congé approuvée par le manager.")
        @PostMapping("/{id}/valider-rh")
        public ResponseEntity<?> validerRH(@PathVariable Long id) {
            try {
                demandeCongeService.validerParRH(id);
                return ResponseEntity.ok().body(Map.of("message", "Demande validée définitivement par le RH."));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(e.getMessage());
            }
        }

        @Operation(summary = "Obtenir toutes les demandes de congé pour le RH",
                description = "Retourne toutes les demandes de congé soumises, pour examen par le service RH.")
        @GetMapping("/toutes")
        public ResponseEntity<List<DemandeConge>> getAllDemandes() {
            return ResponseEntity.ok(demandeCongeService.getToutesLesDemandesRH());
        }

        @Operation(summary = "Refuser une demande de congé",
                description = "Permet au manager ou au RH de refuser une demande de congé soumise.")
        @PostMapping("/{id}/refuser")
        public ResponseEntity<?> refuser(@PathVariable Long id) {
            try {
                demandeCongeService.refuserDemande(id);
                return ResponseEntity.ok().body(Map.of("message", "Demande refusée"));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(e.getMessage());
            }
        }

        @Operation(summary = "Annuler une demande de congé",
                description = "Permet à l'employé d'annuler sa demande. Si elle était déjà validée par le RH, le solde est recrédité.")
        @PostMapping("/{id}/annuler")
        public ResponseEntity<?> annuler(@PathVariable Long id) {
            try {
                demandeCongeService.annulerDemande(id);
                return ResponseEntity.ok().body(Map.of("message", "Demande annulée avec succès. Votre solde a été mis à jour si nécessaire."));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(e.getMessage());
            }
        }

        @Operation(summary = "Nettoyer les demandes expirées",
                description = "Action manuelle pour annuler toutes les demandes dont la date de début est passée.")
        @PostMapping("/nettoyer-expirees")
        public ResponseEntity<?> nettoyerDemandes() {
            try {
                demandeCongeService.annulerDemandesExpirees();
                return ResponseEntity.ok(Map.of("message", "Le nettoyage des demandes expirées a été effectué."));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(e.getMessage());
            }
        }

        @Operation(summary = "Saisie directe d'un congé par le RH",
                description = "Permet au RH de créer un congé déjà validé pour un employé (ex: congé flottant déclaré par téléphone).")
        @PostMapping("/saisie-rh")
        public ResponseEntity<?> saisirCongeRH(@RequestBody SaisieCongeRHRequest request) {
            try {
                DemandeConge congeSaisi = demandeCongeService.saisirCongeParRH(request);
                return ResponseEntity.ok(Map.of(
                        "message", "Congé enregistré et validé avec succès",
                        "id", congeSaisi.getId()
                ));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
            }
        }

        @Operation(summary = "Statistiques de congés par ID",
                description = "Retourne les statistiques de consommation de congés pour un employé donné, regroupées par type de congé.")
        @GetMapping("/stats/consommation/{employeId}")
        public ResponseEntity<List<Object[]>> getStatsById(
                @PathVariable Long employeId,
                @RequestParam(required = false) Integer annee) {

            return ResponseEntity.ok(demandeCongeService.getStatsParId(employeId, annee));
        }

        @Operation(summary = "Modifier une demande de congé existante",
                description = "Permet à l'employé de modifier sa demande tant qu'elle est encore en attente de validation.")
        @PutMapping("/{id}")
        public ResponseEntity<?> modifier(@PathVariable Long id, @RequestBody DemandeCongeDTO dto) {
            try {
                // Appelle la méthode du service que nous avons créée précédemment
                DemandeConge demandeModifiee = demandeCongeService.modifierDemande(id, dto);
                return ResponseEntity.ok(demandeModifiee);
            } catch (RuntimeException e) {
                // Capture les erreurs métiers (ex: statut déjà validé, dates invalides)
                return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
            } catch (Exception e) {
                return ResponseEntity.internalServerError().body(Map.of("message", "Une erreur inattendue est survenue."));
            }
        }
    }