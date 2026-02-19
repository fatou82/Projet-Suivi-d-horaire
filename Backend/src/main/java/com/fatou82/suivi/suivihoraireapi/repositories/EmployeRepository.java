package com.fatou82.suivi.suivihoraireapi.repositories;

import com.fatou82.suivi.suivihoraireapi.entities.Employe;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
// JpaRepository fournit automatiquement save(), findAll(), findById(), etc.
public interface EmployeRepository extends JpaRepository<Employe, Long> {
    
    // Méthode standard pour l'authentification
    Optional<Employe> findByEmail(String email);
    
    // Trouve le dernier employé pour un poste donné (méthode dérivée Spring Data JPA)
    Optional<Employe> findTopByPoste_IdOrderByIdDesc(Long posteId);

    // Méthode pour compter les employés rattachés à un poste spécifique
    long countByPosteId(Long posteId);

    // Vérifie s'il existe au moins un employé possédant le rôle donné
    boolean existsByRolesNom(com.fatou82.suivi.suivihoraireapi.enums.RoleType nom);

    @Modifying
    @Query("UPDATE Employe e SET e.soldeConge = e.soldeConge + :diff")
    void incrementerTousLesSoldes(@Param("diff") int diff);

    // Récupérer tous les employés qui ont le rôle 'MANAGER'
    @Query("SELECT e FROM Employe e JOIN e.roles r WHERE r.nom = 'MANAGER'")
    List<Employe> findAllManagers();

    // Récupérer les employés qui ont uniquement le rôle 'EMPLOYE'
    // et qui ne sont pas encore rattachés à un manager (ou pour un changement)
    @Query("SELECT e FROM Employe e JOIN e.roles r " +
            "WHERE r.nom = 'EMPLOYE' " +
            "AND e.actif = true")
    List<Employe> findAvailableEmployees();

    // Récupérer les membres de l'équipe d'un manager spécifique
    @Query("SELECT e FROM Employe e JOIN e.managers m WHERE m.id = :managerId")
    List<Employe> findByManagerId(@Param("managerId") Long managerId);

    // Récupérer tous les employés actifs
    List<Employe> findAllByActifTrue();

    long countByActifTrue();

    @Query("SELECT COUNT(e) FROM Employe e JOIN e.managers m WHERE m.id = :managerId AND e.actif = true")
    long countByManagerId(@Param("managerId") Long managerId);

    @Query("SELECT m.nom FROM Employe e JOIN e.managers m WHERE e.id = :employeId")
    List<String> findManagerNamesByEmployeId(@Param("employeId") Long employeId);

}