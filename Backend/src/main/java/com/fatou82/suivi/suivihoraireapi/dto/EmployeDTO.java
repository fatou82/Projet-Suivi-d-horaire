package com.fatou82.suivi.suivihoraireapi.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data // Génère Getters, Setters, toString, equals/hashCode
public class EmployeDTO {
    
    // Champs de base
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String matricule;
    private LocalDate dateEmbauche;
    private Integer soldeConge;
    private String adresse;
    private String numero;
    private Boolean actif;
    private String motDePasse; // Nécessaire dans toEntity, ignoré dans toDto
    private String posteNom; // Mappé depuis Poste.nom
    private List<String> roleNames; // Mappé depuis Set<Role>
    private List<Long> managerIds;      // Liste des IDs des managers
    private List<String> managerNoms;
    private int nbMembres;
    private List<String> nomsMembres;
    private String nomEquipe;

    // Les autres listes (demandesConge, absences, etc.) seront ajoutées plus tard
}