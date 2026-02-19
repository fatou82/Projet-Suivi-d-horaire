package com.fatou82.suivi.suivihoraireapi.repositories;

import com.fatou82.suivi.suivihoraireapi.entities.Alerte;
import com.fatou82.suivi.suivihoraireapi.enums.AbsenceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AlerteRepository extends JpaRepository<Alerte, Long> {

    // Récupérer les alertes non traitées de l'équipe d'un manager
    @Query("SELECT a FROM Alerte a JOIN a.employe e JOIN e.managers m " +
            "WHERE m.id = :managerId AND a.estTraitee = false")
    List<Alerte> findAlertesNonTraiteesParManager(@Param("managerId") Long managerId);

    // Historique des alertes traitées pour un manager
    @Query("SELECT a FROM Alerte a JOIN a.employe e JOIN e.managers m " +
            "WHERE m.id = :managerId AND a.estTraitee = true")
    List<Alerte> findHistoriqueAlertesParManager(@Param("managerId") Long managerId);

    boolean existsByEmployeIdAndDateAbsence(Long employeId, LocalDate dateAbsence);

    List<Alerte> findByDateAbsence(LocalDate date);

    @Query("SELECT a FROM Alerte a JOIN a.employe e JOIN e.managers m " +
            "WHERE m.id = :managerId " +
            "ORDER BY a.dateAbsence DESC")
    List<Alerte> findAllByManagerId(@Param("managerId") Long managerId);

    @Query("SELECT DISTINCT a FROM Alerte a JOIN a.employe e JOIN e.managers m " +
            "WHERE m.id = :managerId AND a.dateAbsence = :date " +
            "ORDER BY a.id DESC")
    List<Alerte> findByManagerIdAndDateAbsence(@Param("managerId") Long managerId, @Param("date") LocalDate date);

    Optional<Alerte> findByEmployeIdAndDateAbsence(Long employeId, LocalDate dateAbsence);

    @Query("SELECT a FROM Alerte a JOIN a.employe e JOIN e.managers m " +
            "WHERE m.id = :managerId " +
            "AND (:type IS NULL OR a.type = :type) " +
            "ORDER BY a.dateAbsence DESC")
    List<Alerte> findByManagerAndOptionalType(@Param("managerId") Long managerId, @Param("type") AbsenceStatus type);

    @Query("SELECT a FROM Alerte a JOIN a.employe e JOIN e.managers m " +
            "WHERE m.id = :managerId AND a.dateAbsence = :date AND a.type = :type")
    List<Alerte> findByManagerIdAndDateAbsenceAndType(
            @Param("managerId") Long managerId,
            @Param("date") LocalDate date,
            @Param("type") AbsenceStatus type);

    @Query("SELECT COUNT(a) FROM Alerte a WHERE a.dateAbsence BETWEEN :debut AND :fin AND a.type = 'ABSENCE_NON_JUSTIFIEE'")
    long countAbsencesInjustifieesMois(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);

    long countByEstTraiteeFalse();

    @Query("SELECT COUNT(a) FROM Alerte a JOIN a.employe e JOIN e.managers m " +
            "WHERE m.id = :managerId AND a.estTraitee = false")
    long countNonTraiteesParManager(@Param("managerId") Long managerId);

    @Query("SELECT a.type, COUNT(a) FROM Alerte a JOIN a.employe e JOIN e.managers m " +
            "WHERE m.id = :managerId " +
            "AND a.dateAbsence BETWEEN :debut AND :fin " +
            "GROUP BY a.type")
    List<Object[]> getRepartitionTotaleAlertesManager(@Param("managerId") Long managerId, @Param("debut") LocalDate debut, @Param("fin") LocalDate fin);

    List<Alerte> findByEstTraiteeFalse();

    List<Alerte> findByType(AbsenceStatus type);

    List<Alerte> findByDateAbsenceAndType(LocalDate date, AbsenceStatus type);

    @Query("SELECT a FROM Alerte a WHERE a.dateAbsence BETWEEN :debut AND :fin " +
            "AND (:type IS NULL OR a.type = :type) ORDER BY a.dateAbsence DESC")
    List<Alerte> findByPeriodeAndType(
            @Param("debut") LocalDate debut,
            @Param("fin") LocalDate fin,
            @Param("type") AbsenceStatus type);

    long countByDateAbsence(LocalDate date);

    @Query("SELECT COUNT(a) FROM Alerte a WHERE a.employe.id = :id " +
            "AND a.dateAbsence BETWEEN :start AND :end " +
            "AND a.type = com.fatou82.suivi.suivihoraireapi.enums.AbsenceStatus.ABSENCE_NON_JUSTIFIEE")
    long countAbsencesByEmployeAndPeriode(@Param("id") Long id,
                                          @Param("start") LocalDate start,
                                          @Param("end") LocalDate end);

    @Query("SELECT COUNT(a) FROM Alerte a WHERE a.employe.id = :id " +
            "AND a.dateAbsence BETWEEN :start AND :end " +
            "AND a.type = com.fatou82.suivi.suivihoraireapi.enums.AbsenceStatus.RETARD")
    long countRetardsByEmployeAndPeriode(@Param("id") Long id,
                                         @Param("start") LocalDate start,
                                         @Param("end") LocalDate end);

    // Récupérer les alertes des employés qui n'ont AUCUN manager
    @Query("SELECT a FROM Alerte a WHERE a.employe.managers IS EMPTY AND a.estTraitee = false")
    List<Alerte> findAlertesOrphelinesNonTraitees();

    Optional<Alerte> findFirstByEmployeIdAndDateAbsenceOrderByDateAbsenceDesc(Long employeId, LocalDate date);

    @Query("SELECT a FROM Alerte a WHERE " +
            "(cast(:employeId as long) IS NULL OR a.employe.id = :employeId) AND " +
            "(cast(:debut as date) IS NULL OR a.dateAbsence >= :debut) AND " +
            "(cast(:fin as date) IS NULL OR a.dateAbsence <= :fin) AND " +
            "(:type IS NULL OR a.type = :type) " +
            "ORDER BY a.dateAbsence DESC")
    List<Alerte> findHistoriqueGlobalRH(
            @Param("employeId") Long employeId,
            @Param("debut") LocalDate debut,
            @Param("fin") LocalDate fin,
            @Param("type") AbsenceStatus type);
}