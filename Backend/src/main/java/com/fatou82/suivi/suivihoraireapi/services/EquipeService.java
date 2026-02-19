package com.fatou82.suivi.suivihoraireapi.services;

import com.fatou82.suivi.suivihoraireapi.annotations.LogAction;
import com.fatou82.suivi.suivihoraireapi.dto.MembreEquipeDTO;
import com.fatou82.suivi.suivihoraireapi.entities.Alerte;
import com.fatou82.suivi.suivihoraireapi.entities.Employe;
import com.fatou82.suivi.suivihoraireapi.entities.Pointage;
import com.fatou82.suivi.suivihoraireapi.repositories.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EquipeService {

    private final EmployeRepository employeRepo;
    private final PointageRepository pointageRepo;
    private final CongeEffectifRepository congeRepo;
    private final AlerteRepository alerteRepo;

    // Récupérer tous les managers
    public List<Employe> getManagers() {
        return employeRepo.findAllManagers();
    }

    // Récupérer les employés sans équipe (sans manager assigné)
    public List<Employe> getEmployesSansEquipe() {
        return employeRepo.findAvailableEmployees();
    }

    // Affecter une liste d'employés à un manager donné
    @Transactional
    @LogAction(actionType = "AFFECTER_EQUIPE", entite = "Employe")
    public void affecterAEquipe(Long managerId, List<Long> employesIds, String nomEquipe) {
        Employe manager = employeRepo.findById(managerId)
                .orElseThrow(() -> new RuntimeException("Manager non trouvé"));

        // On met à jour le nom de l'équipe du manager immédiatement
        if (nomEquipe != null && !nomEquipe.isEmpty()) {
            manager.setNomEquipe(nomEquipe);
        }

        List<Employe> subordonnes = employeRepo.findAllById(employesIds);
        for (Employe emp : subordonnes) {
            emp.getManagers().add(manager);
            manager.getSubordonnes().add(emp);
            employeRepo.save(emp);
        }
        employeRepo.save(manager);
    }

    // Retirer un employé d'une équipe spécifique
    @Transactional
    @LogAction(actionType = "RETIRER_EQUIPE", entite = "Employe")
    public void retirerDeLEquipe(Long managerId, Long employeId) {
        Employe emp = employeRepo.findById(employeId)
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        // On retire uniquement ce manager spécifique
        emp.getManagers().removeIf(m -> m.getId().equals(managerId));
        employeRepo.save(emp);
    }

    // Récupérer les managers ayant au moins un membre dans leur équipe
    @Transactional
    public List<Employe> getManagersAyantUneEquipe() {
        // Utilise une requête personnalisée ou filtre la liste
        return employeRepo.findAllManagers().stream()
                .filter(m -> m.getSubordonnes() != null && !m.getSubordonnes().isEmpty())
                .toList();
    }

    // Récupérer les membres de l'équipe d'un manager spécifique
    public List<Employe> getMembresParManager(Long managerId) {
        return employeRepo.findByManagerId(managerId);
    }


    @Transactional
    @LogAction(actionType = "RENOMMER_EQUIPE", entite = "Employe")
    public void renommerEquipe(Long managerId, String nouveauNom) {
        Employe manager = employeRepo.findById(managerId)
                .orElseThrow(() -> new RuntimeException("Manager non trouvé"));
        manager.setNomEquipe(nouveauNom);
        employeRepo.save(manager);
    }

    public List<MembreEquipeDTO> getTableauBordEquipe(Long managerId) {
        // 1. On récupère les membres rattachés au manager
        List<Employe> membres = employeRepo.findByManagerId(managerId);
        LocalDate aujourdhui = LocalDate.now();

        return membres.stream()
                .distinct() // Sécurité pour éviter les doublons d'employés
                .map(emp -> {
                    MembreEquipeDTO dto = new MembreEquipeDTO();
                    dto.setId(emp.getId());
                    dto.setNomComplet(emp.getPrenom() + " " + emp.getNom());
                    dto.setPoste(emp.getPoste() != null ? emp.getPoste().getNom() : "Sans poste");
                    dto.setEmail(emp.getEmail());
                    dto.setMatricule(emp.getMatricule());

                    // 2. Recherche du pointage d'ENTREE (Tita passera par ici si elle a pointé)
                    Optional<Pointage> pOpt = pointageRepo.findPointageEntree(
                            emp.getId(), aujourdhui.atStartOfDay(), aujourdhui.atTime(23, 59));

                    if (pOpt.isPresent()) {
                        Pointage p = pOpt.get();
                        dto.setHeureArrivee(p.getHeurePointage().toLocalTime().toString().substring(0, 5));
                        dto.setStatutAujourdhui(p.isEnRetard() ? "EN_RETARD" : "PRESENT");
                    } else {
                        // 3. Logique de secours : on cherche l'ALERTE (Amadou passera par ici)
                        // Utilisation de findByEmployeId... qui peut renvoyer une liste, on prend le premier.
                        Optional<Alerte> alerteOpt = alerteRepo.findByEmployeIdAndDateAbsence(emp.getId(), aujourdhui)
                                .stream()
                                .findFirst(); // CRUCIAL : évite l'erreur "NonUniqueResultException"

                        if (alerteOpt.isPresent()) {
                            Alerte alerte = alerteOpt.get();
                            if (alerte.isEstTraitee()) {
                                dto.setStatutAujourdhui("ABSENCE_JUSTIFIEE");
                            } else if (alerte.getType().name().equals("RETARD")) {
                                dto.setStatutAujourdhui("EN_RETARD");
                            } else {
                                dto.setStatutAujourdhui("ABSENT");
                            }
                        } else {
                            // 4. Dernier recours : Congés
                            boolean enConge = congeRepo.existsByEmployeIdAndDateConge(emp.getId(), aujourdhui);
                            dto.setStatutAujourdhui(enConge ? "EN_CONGE" : "ABSENT");
                        }
                        dto.setHeureArrivee("--:--");
                    }
                    return dto;
                }).collect(Collectors.toList());
    }
}