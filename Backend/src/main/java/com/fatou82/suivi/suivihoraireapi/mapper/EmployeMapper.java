package com.fatou82.suivi.suivihoraireapi.mapper;

import com.fatou82.suivi.suivihoraireapi.dto.EmployeDTO; 
import com.fatou82.suivi.suivihoraireapi.entities.Employe;
import com.fatou82.suivi.suivihoraireapi.entities.Role; 
import com.fatou82.suivi.suivihoraireapi.repositories.RoleRepository;
import com.fatou82.suivi.suivihoraireapi.enums.RoleType; 

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Set; 
import java.util.stream.Collectors; 

@Mapper(componentModel = "spring") 
public abstract class EmployeMapper { 

    // Injection du RoleRepository pour la recherche des entités Role (nécessaire pour DTO -> Entity)
    @Autowired 
    protected RoleRepository roleRepository; 

    // Conversion Entité vers DTO 
    @Mapping(target = "posteNom", source = "poste.nom")
    @Mapping(target = "roleNames",
            expression = "java(employe.getRoles().stream().map(r -> r.getNom().name()).collect(java.util.stream.Collectors.toList()))")
    @Mapping(target = "motDePasse", ignore = true)

    // Mapping pour le manager
    @Mapping(target = "managerIds",
            expression = "java(employe.getManagers() != null ? employe.getManagers().stream().map(m -> m.getId()).collect(java.util.stream.Collectors.toList()) : java.util.Collections.emptyList())")
    @Mapping(target = "managerNoms",
            expression = "java(employe.getManagers() != null ? employe.getManagers().stream().map(m -> m.getPrenom() + ' ' + m.getNom()).collect(java.util.stream.Collectors.toList()) : java.util.Collections.emptyList())")

    // Mapping pour les subordonnés
    @Mapping(target = "nbMembres", expression = "java(employe.getSubordonnes() != null ? employe.getSubordonnes().size() : 0)")
    @Mapping(target = "nomsMembres", expression = "java(employe.getSubordonnes() != null ? employe.getSubordonnes().stream().map(s -> s.getPrenom() + ' ' + s.getNom()).collect(java.util.stream.Collectors.toList()) : java.util.Collections.emptyList())")
    public abstract EmployeDTO toDto(Employe employe);

    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "poste", ignore = true)
    @Mapping(target = "demandesConge", ignore = true)
    @Mapping(target = "absences", ignore = true)
    @Mapping(target = "pointages", ignore = true)
    @Mapping(target = "auditLogs", ignore = true)
    @Mapping(target = "congeEffectifs", ignore = true)
    @Mapping(target = "managers", ignore = true)
    @Mapping(target = "subordonnes", ignore = true)

    // Conversion DTO vers Entité (utilise automatiquement mapRolesToEntity)
    public abstract Employe toEntity(EmployeDTO employeDTO);
    
    // Mappage de liste
    public abstract List<EmployeDTO> toDtoList(List<Employe> employes);
    
    // -------------------------------------------------------------------------
    // MÉTHODE CUSTOM MAPSTRUCT POUR LA CONVERSION List<String> -> Set<Role>
    // -------------------------------------------------------------------------

    protected Set<Role> mapRolesToEntity(List<String> roleNames) {
        if (roleNames == null || roleRepository == null) {
            return Set.of();
        }
        
        return roleNames.stream()
                .map(RoleType::valueOf) // Convertit la chaîne en Enum RoleType
                .map(roleRepository::findByNom) // Cherche l'Optional<Role> dans la BDD
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .collect(Collectors.toSet());
    }
}