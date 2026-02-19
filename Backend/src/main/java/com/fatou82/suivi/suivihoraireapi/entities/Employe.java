package com.fatou82.suivi.suivihoraireapi.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;
import java.util.*;
import org.hibernate.envers.NotAudited;

import org.hibernate.envers.Audited;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Audited
@lombok.EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Employe {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @lombok.EqualsAndHashCode.Include
    private Long id;

    private String nom;
    private String prenom;
    private String numero;

    @Column(nullable =  false, unique = true)
    private String email;

    @Column(nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String motDePasse;

    @Column(nullable = false, unique = true)
    private String matricule;  //matricule : string (Format : EP-CPT-0001)

    private LocalDate dateEmbauche;
    
    private Integer soldeConge;
    private String adresse;
    private Boolean actif = true;
    private String nomEquipe;

    // Relation MANY-TO-MANY (Employe <-> Role)
    @ManyToMany(fetch = FetchType.EAGER) // Charger les rôles immédiatement pour la sécurité
    @JoinTable(
        name = "employe_role", // Nom de la table de jointure
        joinColumns = @JoinColumn(name = "employe_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @lombok.ToString.Exclude
    private Set<Role> roles; // Un Employe peut avoir plusieurs Roles

    // Relation avec Poste (Many-to-One)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "poste_id", nullable = false)
    @lombok.ToString.Exclude
    private Poste poste; // Un Employe est rattaché à 1 Poste

    // Relation avec DemandeConge (1 Employe peut 'faire' plusieurs DemandeConge)
    @OneToMany(mappedBy = "demandeur", fetch = FetchType.LAZY)
    @lombok.ToString.Exclude
    @JsonIgnore
    private Set<DemandeConge> demandesConge;

    // Relation avec Absence (1 Employe 'possede' plusieurs Absence)
    @OneToMany(mappedBy = "employe", fetch = FetchType.LAZY)
    @lombok.ToString.Exclude
    @JsonIgnore
    private Set<Alerte> absences;

    // Relation avec Pointage (1 Employe 'effectue' plusieurs Pointage)
    @OneToMany(mappedBy = "employe", fetch = FetchType.LAZY)
    @lombok.ToString.Exclude
    @JsonManagedReference
    private Set<Pointage> pointages;

    // Relation avec AuditLog (1 Employe 'genere' plusieurs AuditLog)
    @NotAudited
    @OneToMany(mappedBy = "employe", fetch = FetchType.LAZY)
    @lombok.ToString.Exclude
    @JsonIgnore
    private Set<AuditLog> auditLogs;

    // Relation avec CongeEffectif (1 Employe 'avoir' plusieurs CongeEffectif)
    @OneToMany(mappedBy = "employe", fetch = FetchType.LAZY)
    @lombok.ToString.Exclude
    @JsonIgnore
    private Set<CongeEffectif> congeEffectifs;

    // Relation avec Manager (Many-to-One)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "hierarchie_equipes",
            joinColumns = @JoinColumn(name = "subordonne_id"),
            inverseJoinColumns = @JoinColumn(name = "manager_id")
    )
    @lombok.ToString.Exclude
    @JsonIgnore
    private Set<Employe> managers = new HashSet<>(); // Plusieurs supérieurs possibles

    @ManyToMany(mappedBy = "managers", fetch = FetchType.LAZY)
    @lombok.ToString.Exclude
    @JsonIgnore
    private Set<Employe> subordonnes = new HashSet<>();

}
