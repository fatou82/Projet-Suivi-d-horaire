package com.fatou82.suivi.suivihoraireapi.services;

import com.fatou82.suivi.suivihoraireapi.annotations.LogAction;
import com.fatou82.suivi.suivihoraireapi.entities.TypeConge;
import com.fatou82.suivi.suivihoraireapi.repositories.CongeEffectifRepository;
import com.fatou82.suivi.suivihoraireapi.repositories.DemandeCongeRepository;
import com.fatou82.suivi.suivihoraireapi.repositories.TypeCongeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TypeCongeService {

    private final TypeCongeRepository typeCongeRepository;
    private final DemandeCongeRepository demandeCongeRepository;
    private final CongeEffectifRepository congeEffectifRepository;

    public List<TypeConge> getAllTypes() {
        return typeCongeRepository.findAll();
    }

    @LogAction(actionType = "CREATE_TYPECONGE", entite = "TypeConge")
    public TypeConge saveTypeConge(TypeConge typeConge) {
        return typeCongeRepository.save(typeConge);
    }

    // 1. Vérifier les dépendances avant suppression
    public void deleteTypeConge(Long id) {
        // 1. Vérifier si des demandes de congés utilisent ce type
        boolean hasDemandes = demandeCongeRepository.existsByTypeCongeId(id);
        // 2. Vérifier si des congés effectifs y sont rattachés
        boolean hasCongesEffectifs = congeEffectifRepository.existsByTypeCongeId(id);

        if (hasDemandes || hasCongesEffectifs) {
            throw new RuntimeException("Suppression impossible : ce type de congé est utilisé dans des dossiers d'employés.");
        }

        typeCongeRepository.deleteById(id);
    }

    @LogAction(actionType = "UPDATE_TYPECONGE", entite = "TypeConge")
    public TypeConge updateTypeConge(Long id, TypeConge typeDetails) {
        TypeConge type = typeCongeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Type de congé non trouvé"));

        type.setNom(typeDetails.getNom());

        // Lombok générera setMax... avec un M majuscule automatiquement
        type.setMaxJoursParTypeConge(typeDetails.getMaxJoursParTypeConge());

        return typeCongeRepository.save(type);
    }
}