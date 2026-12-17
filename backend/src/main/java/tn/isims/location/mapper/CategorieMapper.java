package tn.isims.location.mapper;

import org.mapstruct.*;
import tn.isims.location.dto.request.CategorieRequest;
import tn.isims.location.dto.response.CategorieResponse;
import tn.isims.location.entities.Categorie;

import java.util.Collection;
import java.util.List;

@Mapper(componentModel = "spring")
public interface CategorieMapper {
    CategorieResponse toResponse(Categorie categorie);

    List<CategorieResponse> toResponses(Collection<Categorie> categories);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicules", ignore = true)
    @Mapping(target = "tarifs", ignore = true)
    Categorie toEntity(CategorieRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicules", ignore = true)
    @Mapping(target = "tarifs", ignore = true)
    void update(@MappingTarget Categorie categorie, CategorieRequest request);
}
