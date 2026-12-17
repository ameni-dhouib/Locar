package tn.isims.location.mapper;

import org.mapstruct.*;
import tn.isims.location.dto.request.TarifSaisonnierRequest;
import tn.isims.location.dto.response.TarifSaisonnierResponse;
import tn.isims.location.entities.TarifSaisonnier;

import java.util.List;

@Mapper(componentModel = "spring", uses = CategorieMapper.class)
public interface TarifSaisonnierMapper {
    TarifSaisonnierResponse toResponse(TarifSaisonnier tarif);

    List<TarifSaisonnierResponse> toResponses(List<TarifSaisonnier> tarifs);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categories", ignore = true)
    TarifSaisonnier toEntity(TarifSaisonnierRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categories", ignore = true)
    void update(@MappingTarget TarifSaisonnier tarif, TarifSaisonnierRequest request);
}
