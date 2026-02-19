package com.fatou82.suivi.suivihoraireapi.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;

import java.util.Set;

@Entity
@Audited
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TypeConge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private Integer maxJoursParTypeConge;

    @OneToMany(mappedBy = "typeConge")
    @JsonIgnore
    private Set<DemandeConge> demandes;
}
