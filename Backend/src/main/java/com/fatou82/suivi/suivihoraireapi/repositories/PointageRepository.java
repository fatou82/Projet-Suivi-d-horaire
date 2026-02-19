package com.fatou82.suivi.suivihoraireapi.repositories;

import com.fatou82.suivi.suivihoraireapi.entities.Pointage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PointageRepository extends JpaRepository<Pointage, Long> {

    // Récupérer les pointages d'un employé pour une journée spécifique
    @Query("SELECT p FROM Pointage p WHERE p.employe.id = :employeId " +
            "AND p.heurePointage >= :start AND p.heurePointage <= :end")
    List<Pointage> findByEmployeAndDateRange(
            @Param("employeId") Long employeId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("SELECT p FROM Pointage p WHERE p.employe.id = :employeId " +
            "AND p.heurePointage BETWEEN :start AND :end " +
            "AND p.typePointage = 'ENTREE'")
    Optional<Pointage> findPointageEntree(
            @Param("employeId") Long employeId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    // Trouver le dernier pointage de l'employé (pour savoir quel bouton afficher)
    Pointage findTopByEmployeIdOrderByHeurePointageDesc(Long employeId);
    List<Pointage> findByEmployeIdOrderByHeurePointageDesc(Long employeId);

    @Query("SELECT COUNT(DISTINCT p.employe.id) FROM Pointage p " +
            "WHERE p.heurePointage BETWEEN :debut AND :fin " +
            "AND p.typePointage = 'ENTREE'")
    long countByDate(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);

    @Query("SELECT COUNT(DISTINCT p.employe.id) FROM Pointage p JOIN p.employe e JOIN e.managers m " +
            "WHERE m.id = :managerId " +
            "AND p.heurePointage BETWEEN :start AND :end " +
            "AND p.typePointage = 'ENTREE'") // On ne compte que les arrivées uniques
    long countPresentsParEquipe(@Param("managerId") Long managerId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT CAST(p.heurePointage AS date), COUNT(DISTINCT p.employe.id) " +
            "FROM Pointage p JOIN p.employe e JOIN e.managers m " +
            "WHERE m.id = :managerId AND p.heurePointage BETWEEN :start AND :end " +
            "AND p.typePointage = 'ENTREE' " +
            "GROUP BY CAST(p.heurePointage AS date) " +
            "ORDER BY CAST(p.heurePointage AS date) ASC")
    List<Object[]> getEvolutionPresenceEquipe(
            @Param("managerId") Long managerId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("SELECT COUNT(DISTINCT p.employe.id) FROM Pointage p " +
            "WHERE p.heurePointage >= :debutJour " +
            "AND p.typePointage = 'DEBUT_PAUSE' " +
            "AND p.employe.id NOT IN (" +
            "  SELECT p2.employe.id FROM Pointage p2 " +
            "  WHERE p2.heurePointage >= :debutJour AND p2.typePointage = 'FIN_PAUSE'" +
            ")")
    long countEmployesEnPauseActuellement(@Param("debutJour") LocalDateTime debutJour);

    @Query("SELECT SUM(p.dureeTotale) FROM Pointage p WHERE p.employe.id = :id AND p.heurePointage BETWEEN :start AND :end")
    Double sumDureeByEmployeAndPeriode(Long id, LocalDateTime start, LocalDateTime end);

    List<Pointage> findByEmployeIdAndHeurePointageBetween(Long employeId, LocalDateTime start, LocalDateTime end);

}