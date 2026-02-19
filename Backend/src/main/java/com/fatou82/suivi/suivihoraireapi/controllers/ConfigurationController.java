package com.fatou82.suivi.suivihoraireapi.controllers;

import com.fatou82.suivi.suivihoraireapi.entities.RegleConfiguration;
import com.fatou82.suivi.suivihoraireapi.services.ConfigurationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/configurations")
@Tag(name = "Gestion des configurations", description = "Endpoints pour la gestion des règles de configuration du système.")
public class ConfigurationController {

    @Autowired
    private ConfigurationService configurationService;

    @Operation(summary = "Récupérer toutes les règles de configuration",
               description = "Retourne une liste de toutes les règles de configuration du système.")
    @GetMapping
    public ResponseEntity<List<RegleConfiguration>> getAllConfigs() {
        return ResponseEntity.ok(configurationService.getAllConfigs());
    }

    @Operation(summary = "Mettre à jour plusieurs règles de configuration",
               description = "Permet de mettre à jour une liste de règles de configuration. " +
                             "Si 'applyToAll' est vrai, les modifications s'appliquent à tous les employés.")
    @PutMapping("/bulk")
    public ResponseEntity<Void> updateAllConfigs(
            @RequestBody List<RegleConfiguration> configs,
            @RequestParam(defaultValue = "false") boolean applyToAll) { // Ajoute ce paramètre

        configurationService.updateConfigs(configs, applyToAll);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Récupérer une règle de configuration par clé",
               description = "Retourne une règle de configuration spécifique identifiée par son nom de clé.")
    @GetMapping("/key/{nomCle}")
    public ResponseEntity<RegleConfiguration> getConfigByKey(@PathVariable String nomCle) {
        return configurationService.findByKey(nomCle)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
