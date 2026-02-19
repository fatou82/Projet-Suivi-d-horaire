package com.fatou82.suivi.suivihoraireapi.config;

import com.fatou82.suivi.suivihoraireapi.annotations.LogAction;
import com.fatou82.suivi.suivihoraireapi.entities.*;
import com.fatou82.suivi.suivihoraireapi.enums.PointageType;
import com.fatou82.suivi.suivihoraireapi.services.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogService auditLogService;

    @AfterReturning(pointcut = "@annotation(logAction)", returning = "result")
    public void logAfter(JoinPoint joinPoint, LogAction logAction, Object result) {
        Long idCible = null;
        String details = "";

        try {
            // 1. GESTION DES ENTITÉS CONGÉS
            if (result instanceof TypeConge) {
                TypeConge tc = (TypeConge) result;
                idCible = tc.getId();
                details = String.format("[TYPE CONGÉ] %s | Plafond: %s j",
                        tc.getNom(), tc.getMaxJoursParTypeConge() != null ? tc.getMaxJoursParTypeConge() : "Illimité");
            }
            else if (result instanceof DemandeConge) {
                DemandeConge dc = (DemandeConge) result;
                idCible = dc.getId();
                details = String.format("[DEMANDE] Employé: %s %s | Type: %s | Période: %s au %s | Statut: %s",
                        dc.getDemandeur().getPrenom(), dc.getDemandeur().getNom(),
                        dc.getTypeConge().getNom(), dc.getDateDebut(), dc.getDateFin(), dc.getStatut());
            }

            // 2. GESTION DES MÉTHODES VOID (Validation)
            else if (result == null && (logAction.actionType().contains("VALIDER") || logAction.actionType().contains("REFUSER"))) {
                Object[] args = joinPoint.getArgs();
                if (args.length > 0 && args[0] instanceof Long) {
                    idCible = (Long) args[0];
                    details = String.format("Action [%s] exécutée sur l'ID cible: %d", logAction.actionType(), idCible);
                }
            }

            // 3. GESTION DES POINTAGES
            else if (result instanceof Pointage) {
                Pointage p = (Pointage) result;
                idCible = p.getId();
                String heureFmt = p.getHeurePointage().toLocalTime().toString().substring(0, 5);
                if (PointageType.SORTIE.equals(p.getTypePointage())) {
                    details = String.format("[SORTIE] Pointage à %s | Durée travaillée : %.2f h", heureFmt, p.getDureeTotale());
                } else {
                    details = String.format("[%s] Pointage enregistré à %s", p.getTypePointage(), heureFmt);
                }
            }

            // 4. GESTION DES EMPLOYÉS
            else if (result instanceof Employe) {
                Employe emp = (Employe) result;
                idCible = emp.getId();
                String tousLesRoles = (emp.getRoles() != null) ? emp.getRoles().stream()
                        .map(role -> role.getNom().toString())
                        .collect(Collectors.joining(", ")) : "Aucun rôle";
                details = String.format("Employé: %s %s (Matricule: %s) | Rôles: %s",
                        emp.getPrenom(), emp.getNom(), emp.getMatricule(), tousLesRoles);
            }

        } catch (Exception e) {
            details = "Erreur capture audit: " + logAction.actionType() + " - " + e.getMessage();
        }

        if (details.isEmpty()) {
            details = "Action effectuée sur l'entité : " + logAction.entite();
        }

        // --- APPEL DU SERVICE D'AUDIT (CORRIGÉ) ---
        // On appelle simplement la méthode du service, on ne la définit pas ici !
        auditLogService.logAdminAction(
                logAction.actionType(),
                logAction.entite(),
                idCible,
                details
        );
    }
}