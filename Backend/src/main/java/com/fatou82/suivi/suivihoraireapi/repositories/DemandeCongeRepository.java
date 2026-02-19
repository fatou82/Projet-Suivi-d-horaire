package com.fatou82.suivi.suivihoraireapi.repositories;

import com.fatou82.suivi.suivihoraireapi.entities.DemandeConge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DemandeCongeRepository extends JpaRepository<DemandeConge, Long> {
    // Récupérer les demandes de congé d'un employé spécifique
    List<DemandeConge> findByDemandeurId(Long employeId);
    boolean existsByTypeCongeId(Long typeCongeId);

    // Récupérer les demandes de congé pour les employés sous un manager spécifique
    @Query("SELECT d FROM DemandeConge d JOIN d.demandeur e JOIN e.managers m WHERE m.id = :managerId")
    List<DemandeConge> findByManagerId(@Param("managerId") Long managerId);

    @Query("SELECT COUNT(d) FROM DemandeConge d WHERE d.statut = 'ANNULEE' AND d.dateDemande BETWEEN :debut AND :fin")
    long countAnnulationsMois(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);

    @Query("SELECT d.statut, COUNT(d) FROM DemandeConge d " +
            "GROUP BY d.statut") // On enlève le WHERE dateDemande
    List<Object[]> getRepartitionParStatut();

    @Query("SELECT COUNT(d) FROM DemandeConge d JOIN d.demandeur e JOIN e.managers m " +
            "WHERE m.id = :managerId AND d.statut = 'EN_ATTENTE' " +
            "AND d.dateDemande BETWEEN :debut AND :fin")
    long countEnAttenteManagerParPeriode(
            @Param("managerId") Long managerId,
            @Param("debut") LocalDate debut,
            @Param("fin") LocalDate fin
    );

    @Query("SELECT d FROM DemandeConge d WHERE d.dateDebut <= :dateActuelle " +
            "AND (d.statut = 'EN_ATTENTE' OR d.statut = 'APPROUVE_PAR_MANAGER')")
    List<DemandeConge> findDemandesAExpirer(@Param("dateActuelle") LocalDate dateActuelle);

    @Query("SELECT ce.typeConge.nom, COUNT(ce) " +
            "FROM CongeEffectif ce " +
            "WHERE ce.employe.id = :employeId " +
            "AND YEAR(ce.dateConge) = :annee " +
            "GROUP BY ce.typeConge.nom")
    List<Object[]> getStatsConsommationParId(@Param("employeId") Long employeId, @Param("annee") int annee);
}