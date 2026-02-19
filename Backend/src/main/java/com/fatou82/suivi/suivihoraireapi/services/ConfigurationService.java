package com.fatou82.suivi.suivihoraireapi.services;

import com.fatou82.suivi.suivihoraireapi.annotations.LogAction;
import com.fatou82.suivi.suivihoraireapi.entities.Employe;
import com.fatou82.suivi.suivihoraireapi.entities.RegleConfiguration;
import com.fatou82.suivi.suivihoraireapi.repositories.EmployeRepository;
import com.fatou82.suivi.suivihoraireapi.repositories.RegleConfigurationRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ConfigurationService {
    @Autowired
    private RegleConfigurationRepository repo;
    @Autowired
    private EmployeRepository employeRepository;

    // Récupérer tous les paramètres de configuration
    public List<RegleConfiguration> getAllConfigs() {
        return repo.findAll();
    }

    // Mettre à jour plusieurs configurations en une seule fois
    @LogAction(actionType = "UPDATE_CONFIGS", entite = "RegleConfiguration")
    @Transactional
    public void updateConfigs(List<RegleConfiguration> configs, boolean applyToAll) {
        // 1. Gestion du solde de congé si demandé
        if (applyToAll) {
            configs.stream()
                    .filter(c -> "SOLDE_CONGE_INITIAL".equals(c.getNomCle()))
                    .findFirst()
                    .ifPresent(newConfig -> {
                        // On récupère l'ancienne valeur en base via 'repo'
                        repo.findByNomCle("SOLDE_CONGE_INITIAL").ifPresent(oldConfig -> {
                            try {
                                int ancien = Integer.parseInt(oldConfig.getValeur());
                                int nouveau = Integer.parseInt(newConfig.getValeur());
                                int difference = nouveau - ancien;

                                if (difference != 0) {
                                    // On met à jour TOUS les employés en leur ajoutant la différence
                                    employeRepository.incrementerTousLesSoldes(difference);
                                }
                            } catch (NumberFormatException e) {
                                // Log l'erreur si la valeur n'est pas un chiffre
                            }
                        });
                    });
        }

        // 2. Sauvegarde de TOUTES les configs (on utilise 'repo')
        repo.saveAll(configs);
    }

    // Trouver une configuration par sa clé
    public Optional<RegleConfiguration> findByKey(String nomCle) {
        return repo.findByNomCle(nomCle);
    }
}
