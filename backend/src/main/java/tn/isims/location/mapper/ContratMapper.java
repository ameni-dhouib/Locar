package tn.isims.location.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.isims.location.dto.response.ContratResponse;
import tn.isims.location.entities.Contrat;

@Mapper(componentModel = "spring")
public interface ContratMapper {
    @Mapping(target = "reservationId", source = "reservation.id")
    @Mapping(target = "montantLocation", source = "reservation.montantEstime")
    @Mapping(target = "clientNom", expression = "java(c.getReservation().getClient().getPrenom() + \" \" + c.getReservation().getClient().getNom())")
    @Mapping(target = "vehiculeLibelle", expression = "java(c.getReservation().getVehicule().getMarque() + \" \" + c.getReservation().getVehicule().getModele())")
    @Mapping(target = "immatriculation", source = "reservation.vehicule.immatriculation")
    @Mapping(target = "agenceDepartNom", source = "reservation.agenceDepart.nom")
    @Mapping(target = "agenceRetourNom", source = "reservation.agenceRetour.nom")
    ContratResponse toResponse(Contrat c);
}
