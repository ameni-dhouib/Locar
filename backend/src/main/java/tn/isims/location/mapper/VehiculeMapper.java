package tn.isims.location.mapper;

import org.mapstruct.*;
import tn.isims.location.dto.request.VehiculeRequest;
import tn.isims.location.dto.response.VehiculeResponse;
import tn.isims.location.entities.Vehicule;

import java.util.List;

@Mapper(componentModel = "spring")
public interface VehiculeMapper {
    @Mapping(target = "agenceId", source = "agence.id")
    @Mapping(target = "agenceNom", source = "agence.nom")
    @Mapping(target = "agenceVille", source = "agence.ville")
    @Mapping(target = "categorieId", source = "categorie.id")
    @Mapping(target = "categorieLibelle", source = "categorie.libelle")
    @Mapping(target = "prixJournalier", source = "categorie.prixJournalier")
    VehiculeResponse toResponse(Vehicule vehicule);

    List<VehiculeResponse> toResponses(List<Vehicule> vehicules);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "statut", ignore = true)
    @Mapping(target = "supprime", ignore = true)
    @Mapping(target = "agence", ignore = true)
    @Mapping(target = "categorie", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    @Mapping(target = "maintenances", ignore = true)
    @Mapping(target = "immatriculation", expression = "java(request.immatriculation().trim().toUpperCase())")
    Vehicule toEntity(VehiculeRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "statut", ignore = true)
    @Mapping(target = "supprime", ignore = true)
    @Mapping(target = "agence", ignore = true)
    @Mapping(target = "categorie", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    @Mapping(target = "maintenances", ignore = true)
    @Mapping(target = "immatriculation", expression = "java(request.immatriculation().trim().toUpperCase())")
    void update(@MappingTarget Vehicule vehicule, VehiculeRequest request);
}
