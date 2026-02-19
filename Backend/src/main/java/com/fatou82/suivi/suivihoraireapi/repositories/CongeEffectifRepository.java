package com.fatou82.suivi.suivihoraireapi.repositories;

import com.fatou82.suivi.suivihoraireapi.entities.CongeEffectif;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface CongeEffectifRepository extends JpaRepository<CongeEffectif, Long> {
    // Utile pour vérifier si un employé est en congé à une date précise
    boolean existsByEmployeIdAndDateConge(Long employeId, LocalDate date);
    boolean existsByTypeCongeId(Long typeCongeId);

    @Modifying
    @Transactional
    void deleteByDemandeCongeId(Long demandeId);

    long countByDateConge(LocalDate date);

    @Query("SELECT c.typeConge.nom, COUNT(c) FROM CongeEffectif c " +
            "GROUP BY c.typeConge.nom") // On enlève le filtre de date pour le test
    List<Object[]> getRepartitionParType();

    @Query("SELECT ce.demandeConge.motif FROM CongeEffectif ce " +
            "WHERE ce.employe.id = :empId AND ce.dateConge = :date")
    String findMotifByEmployeAndDate(@Param("empId") Long empId, @Param("date") LocalDate date);
}