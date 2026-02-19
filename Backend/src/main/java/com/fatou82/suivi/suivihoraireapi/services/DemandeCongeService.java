package com.fatou82.suivi.suivihoraireapi.services;

import com.fatou82.suivi.suivihoraireapi.annotations.LogAction;
import com.fatou82.suivi.suivihoraireapi.dto.DemandeCongeDTO;
import com.fatou82.suivi.suivihoraireapi.dto.SaisieCongeRHRequest;
import com.fatou82.suivi.suivihoraireapi.entities.CongeEffectif;
import com.fatou82.suivi.suivihoraireapi.entities.DemandeConge;
import com.fatou82.suivi.suivihoraireapi.entities.Employe;
import com.fatou82.suivi.suivihoraireapi.entities.TypeConge;
import com.fatou82.suivi.suivihoraireapi.enums.DemandeStatus;
import com.fatou82.suivi.suivihoraireapi.repositories.CongeEffectifRepository;
import com.fatou82.suivi.suivihoraireapi.repositories.DemandeCongeRepository;
import com.fatou82.suivi.suivihoraireapi.repositories.EmployeRepository;
import com.fatou82.suivi.suivihoraireapi.repositories.TypeCongeRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DemandeCongeService {
    @Autowired
    private DemandeCongeRepository demandeRepo;
    @Autowired
    private CongeEffectifRepository effectifRepo;
    @Autowired
    private EmployeRepository employeRepo;
    @Autowired
    private TypeCongeRepository typeCongeRepository;
    @Autowired
    private ConfigurationService configService;

    // Récupérer les demandes de congé d'un employé spécifique
    public List<DemandeConge> getDemandesParEmploye(Long employeId) {
        return demandeRepo.findByDemandeurId(employeId);
    }

    @Transactional
    @LogAction(actionType = "VALIDER_MN_CONGE", entite = "DemandeConge")
    public void validerParManager(Long demandeId) {
        DemandeConge demande = demandeRepo.findById(demandeId)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        demande.setApprouveParManager(true);
        demande.setStatut(DemandeStatus.APPROUVE_PAR_MANAGER);
        demandeRepo.save(demande);
    }

    @Transactional
    @LogAction(actionType = "VALIDER_RH_CONGE", entite = "DemandeConge")
    public void validerParRH(Long demandeId) {
        DemandeConge demande = demandeRepo.findById(demandeId)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        if (demande.getStatut() != DemandeStatus.APPROUVE_PAR_MANAGER) {
            throw new RuntimeException("La demande n'a pas encore reçu la validation nécessaire du Manager.");
        }

        if (!demande.getApprouveParManager()) {
            throw new RuntimeException("Le Manager doit valider la demande avant le RH.");
        }

        // 1. Calculer les jours ouvrés
        List<LocalDate> datesOuvrees = getListeDatesOuvrees(demande.getDateDebut(), demande.getDateFin());

        Employe employe = demande.getDemandeur();
        int nbJoursOuvres = datesOuvrees.size();

        // 2. Vérification finale du solde
        if (employe.getSoldeConge() < nbJoursOuvres) {
            throw new RuntimeException("Solde insuffisant ! Requis: " + nbJoursOuvres);
        }

        // 3. Mise à jour finale
        demande.setApprouveParRH(true);
        demande.setStatut(DemandeStatus.VALIDEE);
        employe.setSoldeConge(employe.getSoldeConge() - nbJoursOuvres);

        // 4. Génération des jours effectifs
        for (LocalDate date : datesOuvrees) {
            CongeEffectif effectif = new CongeEffectif();
            effectif.setDateConge(date);
            effectif.setDemandeConge(demande);
            effectif.setEmploye(employe);
            effectif.setTypeConge(demande.getTypeConge());
            effectif.setEstDeductible(true);
            effectifRepo.save(effectif);
        }

        employeRepo.save(employe);
        demandeRepo.save(demande);
    }

    @Transactional
    @LogAction(actionType = "CREATE_DEMANDECONGE", entite = "DemandeConge")
    public DemandeConge creerDemande(DemandeCongeDTO dto) {
        if (dto.getDateDebut().isAfter(dto.getDateFin())) {
            throw new RuntimeException("La date de début doit être avant la date de fin");
        }

        // 1. Récupération des entités
        Employe employe = employeRepo.findById(dto.getEmployeId())
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));
        TypeConge type = typeCongeRepository.findById(dto.getTypeCongeId())
                .orElseThrow(() -> new RuntimeException("Type de congé non trouvé"));

        // 2. CALCUL de la durée
        long nbJoursDemandes = getListeDatesOuvrees(dto.getDateDebut(), dto.getDateFin()).size();

        // VERIFICATIONS (On les regroupe ici)
        if (nbJoursDemandes == 0) {
            throw new RuntimeException("La période sélectionnée ne contient aucun jour ouvré (week-end ou jour férié).");
        }

        if (dto.getMotif() == null || dto.getMotif().trim().isEmpty()) {
            throw new RuntimeException("Le motif est obligatoire pour justifier votre demande.");
        }

        // 3. LOGIQUE RH : Plafond
        if (type.getMaxJoursParTypeConge() != null && nbJoursDemandes > type.getMaxJoursParTypeConge()) {
            throw new RuntimeException("Limite dépassée : Le maximum autorisé pour un '" +
                    type.getNom() + "' est de " + type.getMaxJoursParTypeConge() + " jours.");
        }

        // 4. Gestion automatique du statut selon le manager
        DemandeConge demande = new DemandeConge();
        demande.setDemandeur(employe);
        if (employe.getManagers() == null || employe.getManagers().isEmpty()) {
            demande.setApprouveParManager(true);
            demande.setStatut(DemandeStatus.APPROUVE_PAR_MANAGER);
        } else {
            demande.setApprouveParManager(false);
            demande.setStatut(DemandeStatus.EN_ATTENTE);
        }

        // 5. Création finale
        demande.setTypeConge(type);
        demande.setDateDebut(dto.getDateDebut());
        demande.setDateFin(dto.getDateFin());
        demande.setMotif(dto.getMotif());
        demande.setDateDemande(LocalDate.now());

        return demandeRepo.save(demande);
    }

    @Transactional
    @LogAction(actionType = "REFUSER_DEMANDECONGE", entite = "DemandeConge")
    public void refuserDemande(Long demandeId) {
        DemandeConge demande = demandeRepo.findById(demandeId)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));
        demande.setStatut(DemandeStatus.REFUSEE);
        demandeRepo.save(demande);
    }

    public List<DemandeConge> getToutesLesDemandesRH() {
        // Retourne absolument tout pour que le RH ait une vue d'ensemble
        return demandeRepo.findAll();
    }

    public List<DemandeConge> getDemandesPourMonEquipe(Long managerId) {
        // On laisse la BDD filtrer directement les demandes des subordonnés
        return demandeRepo.findByManagerId(managerId);
    }

    @Transactional
    @LogAction(actionType = "ANNULER_CONGE", entite = "DemandeConge")
    public void annulerDemande(Long demandeId) {
        DemandeConge demande = demandeRepo.findById(demandeId)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        // On ne peut annuler que si le congé n'est pas encore passé
        if (demande.getDateDebut().isBefore(LocalDate.now())) {
            throw new RuntimeException("Impossible d'annuler un congé qui a déjà commencé ou qui est passé.");
        }

        // Si le RH avait déjà validé, il faut rembourser l'employé
        if (demande.getStatut() == DemandeStatus.VALIDEE) {
            long nbJoursARembourser = getListeDatesOuvrees(demande.getDateDebut(), demande.getDateFin()).size();

            Employe employe = demande.getDemandeur();
            employe.setSoldeConge(employe.getSoldeConge() + (int) nbJoursARembourser);

            // Supprimer les jours effectifs pour que le scan d'alerte le voit à nouveau comme absent s'il ne vient pas
            effectifRepo.deleteByDemandeCongeId(demandeId);

            employeRepo.save(employe);
        }

        demande.setStatut(DemandeStatus.ANNULEE);
        demandeRepo.save(demande);
    }

    /**
     * Tâche automatique qui s'exécute chaque nuit à minuit.
     * Elle annule les demandes qui n'ont pas été validées à temps par le RH.
     */
    @Scheduled(cron = "0 0 0 * * *") // Tous les jours à minuit
    @Transactional
    @LogAction(actionType = "CLEANUP_DEMANDES_EXPIREES", entite = "DemandeConge")
    public void annulerDemandesExpirees() {
        LocalDate aujourdhui = LocalDate.now();

        // On récupère les demandes qui n'ont pas atteint le statut VALIDEE
        // et dont la date de début est inférieure ou égale à aujourd'hui
        List<DemandeConge> demandesExpirees = demandeRepo.findDemandesAExpirer(aujourdhui);

        for (DemandeConge demande : demandesExpirees) {
            demande.setStatut(DemandeStatus.ANNULEE);
            // On peut ajouter un petit motif automatique
            demande.setMotif("Annulation automatique : Date de début dépassée sans validation finale.");
            demandeRepo.save(demande);
        }

        if (!demandesExpirees.isEmpty()) {
            System.out.println("LOG: " + demandesExpirees.size() + " demandes expirées ont été annulées.");
        }
    }

    @Transactional
    @LogAction(actionType = "SAISIE_DIRECTE_RH", entite = "DemandeConge")
    public DemandeConge saisirCongeParRH(SaisieCongeRHRequest request) {
        Employe employe = employeRepo.findById(request.employeId())
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));

        TypeConge type = typeCongeRepository.findById(request.typeCongeId())
                .orElseThrow(() -> new RuntimeException("Type de congé non trouvé"));

        List<LocalDate> joursEffectifs = getListeDatesOuvrees(request.dateDebut(), request.dateFin());
        int joursDemandes = joursEffectifs.size();

        if (employe.getSoldeConge() < joursDemandes) {
            throw new RuntimeException("Solde insuffisant ! Solde actuel: " + employe.getSoldeConge());
        }

        // 1. Créer l'objet DemandeConge
        DemandeConge conge = new DemandeConge();
        conge.setDemandeur(employe);
        conge.setTypeConge(type);
        conge.setDateDebut(request.dateDebut());
        conge.setDateFin(request.dateFin());
        conge.setMotif(request.motif());
        conge.setStatut(DemandeStatus.VALIDEE);
        conge.setDateDemande(LocalDate.now());
        conge.setApprouveParManager(true);
        conge.setApprouveParRH(true);

        // 2. SAUVEGARDER la demande d'abord (Crucial pour éviter l'erreur TransientPropertyValueException)
        // Cela génère l'ID de la demande dont CongeEffectif a besoin
        DemandeConge congeEnregistre = demandeRepo.save(conge);

        // 3. Mise à jour du solde de l'employé
        employe.setSoldeConge(employe.getSoldeConge() - (int)joursDemandes);
        employeRepo.save(employe);

        // 4. Génération des jours effectifs en utilisant l'objet déjà sauvegardé
        joursEffectifs.forEach(date -> {
            CongeEffectif effectif = new CongeEffectif();
            effectif.setDateConge(date);
            effectif.setDemandeConge(congeEnregistre); // On utilise l'instance persistée
            effectif.setEmploye(employe);
            effectif.setTypeConge(type);
            effectif.setEstDeductible(true);
            effectifRepo.save(effectif);
        });

        return congeEnregistre;
    }

    public List<Object[]> getStatsParId(Long employeId, Integer annee) {
        // Si l'année n'est pas précisée, on prend l'année actuelle
        int anneeFiltre = (annee != null) ? annee : LocalDate.now().getYear();

        return demandeRepo.getStatsConsommationParId(employeId, anneeFiltre);
    }

    @Transactional
    @LogAction(actionType = "MODIFIER_DEMANDE_CONGE", entite = "DemandeConge")
    public DemandeConge modifierDemande(Long demandeId, DemandeCongeDTO dto) {
        // 1. Vérifier si la demande existe
        DemandeConge demande = demandeRepo.findById(demandeId)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        // 2. SÉCURITÉ : On ne peut modifier que si elle n'a pas encore été validée/refusée
        if (demande.getStatut() != DemandeStatus.EN_ATTENTE) {
            throw new RuntimeException("Impossible de modifier une demande qui est déjà " + demande.getStatut());
        }

        // 3. Vérification des dates
        if (dto.getDateDebut().isAfter(dto.getDateFin())) {
            throw new RuntimeException("La date de début doit être avant la date de fin");
        }

        // 4. Recalcul de la durée pour vérifier les plafonds
        long nbJoursDemandes = getListeDatesOuvrees(dto.getDateDebut(), dto.getDateFin()).size();

        // Ajoute aussi la sécurité pour éviter les demandes sur jours non-ouvrés
        if (nbJoursDemandes == 0) {
            throw new RuntimeException("La période sélectionnée ne contient aucun jour ouvré.");
        }
        TypeConge type = typeCongeRepository.findById(dto.getTypeCongeId())
                .orElseThrow(() -> new RuntimeException("Type de congé non trouvé"));

        if (type.getMaxJoursParTypeConge() != null && nbJoursDemandes > type.getMaxJoursParTypeConge()) {
            throw new RuntimeException("Limite dépassée pour ce type de congé (" + type.getMaxJoursParTypeConge() + " jours).");
        }

        if (dto.getMotif() == null || dto.getMotif().trim().isEmpty()) {
            throw new RuntimeException("Le motif est obligatoire pour justifier votre demande.");
        }

        if (nbJoursDemandes == 0) {
            throw new RuntimeException("La période sélectionnée ne contient aucun jour ouvré (week-end ou jour férié).");
        }

        // 5. Mise à jour des champs
        demande.setTypeConge(type);
        demande.setDateDebut(dto.getDateDebut());
        demande.setDateFin(dto.getDateFin());
        demande.setMotif(dto.getMotif());

        // On peut mettre à jour la date de demande pour montrer qu'elle a été rafraîchie
        demande.setDateDemande(LocalDate.now());

        return demandeRepo.save(demande);
    }

    private List<LocalDate> getListeDatesOuvrees(LocalDate debut, LocalDate fin) {
        // 1. Récupérer les jours fériés configurés
        List<LocalDate> feries = configService.findByKey("JOURS_FERIES")
                .map(c -> java.util.Arrays.stream(c.getValeur().split(","))
                        .filter(s -> !s.isBlank())
                        .map(LocalDate::parse)
                        .collect(Collectors.toList()))
                .orElse(java.util.Collections.emptyList());

        // 2. Filtrage intelligent
        return debut.datesUntil(fin.plusDays(1))
                .filter(date -> {
                    // On ne compte pas si c'est un jour férié
                    if (feries.contains(date)) return false;

                    // On vérifie si le jour de la semaine est ACTIF (ex: LUNDI_ACTIF)
                    String cleJour = date.getDayOfWeek().name() + "_ACTIF";
                    // Note: getDayOfWeek().name() renvoie "MONDAY", "SATURDAY", etc.
                    // Si tes clés en BDD sont en français, utilise un switch.

                    String cleFr = switch (date.getDayOfWeek()) {
                        case MONDAY -> "LUNDI_ACTIF";
                        case TUESDAY -> "MARDI_ACTIF";
                        case WEDNESDAY -> "MERCREDI_ACTIF";
                        case THURSDAY -> "JEUDI_ACTIF";
                        case FRIDAY -> "VENDREDI_ACTIF";
                        case SATURDAY -> "SAMEDI_ACTIF";
                        case SUNDAY -> "DIMANCHE_ACTIF";
                    };

                    return configService.findByKey(cleFr)
                            .map(c -> "true".equals(c.getValeur()))
                            .orElse(false);
                })
                .toList();
    }

}
