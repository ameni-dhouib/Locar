package tn.isims.location.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.isims.location.dto.response.PaiementResponse;
import tn.isims.location.entities.Paiement;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PaiementMapper {
    @Mapping(target = "reservationId", source = "reservation.id")
    PaiementResponse toResponse(Paiement paiement);

    List<PaiementResponse> toResponses(List<Paiement> paiements);
}
