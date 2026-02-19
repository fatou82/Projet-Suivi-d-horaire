package com.fatou82.suivi.suivihoraireapi.mapper;

import com.fatou82.suivi.suivihoraireapi.dto.DemandeCongeDTO;
import com.fatou82.suivi.suivihoraireapi.entities.DemandeConge;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DemandeCongeMapper {

    @Mapping(target = "employeId", source = "demandeur.id")
    @Mapping(target = "employeNomComplet", expression = "java(demande.getDemandeur().getPrenom() + ' ' + demande.getDemandeur().getNom())")
    @Mapping(target = "typeCongeNom", source = "typeConge.nom")
    @Mapping(target = "typeCongeId", source = "typeConge.id")
    DemandeCongeDTO toDto(DemandeConge demande);

    List<DemandeCongeDTO> toDtoList(List<DemandeConge> demandes);
}