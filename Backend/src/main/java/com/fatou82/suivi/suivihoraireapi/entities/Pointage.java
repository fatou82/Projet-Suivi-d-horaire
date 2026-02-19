package com.fatou82.suivi.suivihoraireapi.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import org.hibernate.envers.Audited;

import com.fatou82.suivi.suivihoraireapi.enums.PointageType;

@Entity
@Audited
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pointage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; 

    private LocalDateTime heurePointage; 
    
    @Enumerated(EnumType.STRING)
    private PointageType typePointage; // Enum (ENTREE, DEBUT_PAUSE, FIN_PAUSE, SORTIE)
    
    private Float dureeTotale; 
    private String source;
    private Float heuresSupplementaires = 0.0f;

    @Column(name = "en_retard")
    private boolean enRetard = false;
    // Relation 'effectue' avec Employe
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employe_id", nullable = false)
    @JsonBackReference
    private Employe employe; // Un Employe 'effectue' 1..* Pointage
}
