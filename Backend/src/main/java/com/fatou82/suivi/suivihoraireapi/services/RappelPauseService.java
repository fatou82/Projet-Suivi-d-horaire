package com.fatou82.suivi.suivihoraireapi.services;

import com.fatou82.suivi.suivihoraireapi.entities.Employe;
import com.fatou82.suivi.suivihoraireapi.repositories.EmployeRepository;
import com.fatou82.suivi.suivihoraireapi.repositories.RegleConfigurationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RappelPauseService {

    private final RegleConfigurationRepository configRepo;
    private final EmployeRepository employeRepo;
    private final EmailService emailService;

    // Le cron tourne chaque minute du lundi au vendredi
    @Scheduled(cron = "0 * * * * MON-FRI")
    public void verifierEtEnvoyerRappels() {
        LocalTime maintenant = LocalTime.now().withSecond(0).withNano(0);

        // 1. Récupération des seuils modifiables depuis la config
        LocalTime debutPause = configRepo.findByNomCle("PAUSE_DEBUT_AUTORISE")
                .map(r -> LocalTime.parse(r.getValeur()))
                .orElse(LocalTime.of(13, 0)); // Valeur par défaut si non trouvé

        LocalTime finPause = configRepo.findByNomCle("PAUSE_FIN_AUTORISE")
                .map(r -> LocalTime.parse(r.getValeur()))
                .orElse(LocalTime.of(14, 0));

        // 2. Calcul des moments de rappel (-5 minutes)
        LocalTime rappelDebut = debutPause.minusMinutes(5);
        LocalTime rappelFin = finPause.minusMinutes(5);

        // 3. Logique d'envoi
        if (maintenant.equals(rappelDebut)) {
            envoyerATous("Le temps de pause commence dans 5 minutes (" + debutPause + "). Pensez à pointer votre DEBUT DE PAUSE.");
        }
        else if (maintenant.equals(rappelFin)) {
            envoyerATous("Le temps de pause se termine dans 5 minutes (" + finPause + "). Pensez à pointer votre REPRISE.");
        }
    }

    private void envoyerATous(String message) {
        List<Employe> actifs = employeRepo.findAllByActifTrue();
        for (Employe emp : actifs) {
            if (emp.getEmail() != null) {
                emailService.envoyerRappelPause(emp.getEmail(), message);
            }
        }
    }
}