package com.fatou82.suivi.suivihoraireapi.controllers;

import com.fatou82.suivi.suivihoraireapi.entities.TypeConge;
import com.fatou82.suivi.suivihoraireapi.services.TypeCongeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rh/types-conges")
@RequiredArgsConstructor
@Tag(name = "Gestion des types de congés", description = "Endpoints pour la gestion des types de congés.")
public class TypeCongeController {

    private final TypeCongeService typeCongeService;

    @Operation(summary = "Obtenir tous les types de congés",
               description = "Retourne une liste de tous les types de congés disponibles.")
    @GetMapping
    public List<TypeConge> getAll() {
        return typeCongeService.getAllTypes();
    }

    @Operation(summary = "Créer un nouveau type de congé",
               description = "Permet de créer un nouveau type de congé.")
    @PostMapping
    public TypeConge create(@RequestBody TypeConge typeConge) {
        return typeCongeService.saveTypeConge(typeConge);
    }

    @Operation(summary = "Mettre à jour un type de congé existant",
               description = "Permet de mettre à jour les informations d'un type de congé existant.")
    @PutMapping("/{id}")
    public ResponseEntity<TypeConge> update(@PathVariable Long id, @RequestBody TypeConge details) {
        return ResponseEntity.ok(typeCongeService.updateTypeConge(id, details));
    }

    @Operation(summary = "Supprimer un type de congé",
               description = "Permet de supprimer un type de congé, si aucun dossier d'employé ne l'utilise.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        typeCongeService.deleteTypeConge(id);
        return ResponseEntity.noContent().build();
    }
}