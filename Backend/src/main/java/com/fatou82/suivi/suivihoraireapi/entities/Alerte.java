package com.fatou82.suivi.suivihoraireapi.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

import com.fatou82.suivi.suivihoraireapi.enums.AbsenceStatus;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Data
@NoArgsConstructor
@AllArgsConstructor
@lombok.EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Alerte {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDate dateAbsence;

    @Enumerated(EnumType.STRING)
    private AbsenceStatus type;

    private String motifAutomatique;

    private boolean estTraitee = false;
    private String justificationManager;
    private boolean estDeductible = true;
    private String heurePointageEffectif;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employe_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "absences", "pointages", "demandesConge", "congeEffectifs", "managers", "subordonnes"})
    private Employe employe;

}
