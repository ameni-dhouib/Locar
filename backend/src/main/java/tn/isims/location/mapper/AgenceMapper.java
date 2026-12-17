package tn.isims.location.mapper;

import org.mapstruct.*;
import tn.isims.location.dto.request.AgenceRequest;
import tn.isims.location.dto.response.AgenceResponse;
import tn.isims.location.entities.Agence;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AgenceMapper {
    AgenceResponse toResponse(Agence agence);

    List<AgenceResponse> toResponses(List<Agence> agences);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicules", ignore = true)
    @Mapping(target = "agents", ignore = true)
    Agence toEntity(AgenceRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicules", ignore = true)
    @Mapping(target = "agents", ignore = true)
    void update(@MappingTarget Agence agence, AgenceRequest request);
}
