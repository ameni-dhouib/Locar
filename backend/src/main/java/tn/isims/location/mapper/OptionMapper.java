package tn.isims.location.mapper;

import org.mapstruct.*;
import tn.isims.location.dto.request.OptionRequest;
import tn.isims.location.dto.response.OptionResponse;
import tn.isims.location.entities.Option;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OptionMapper {
    OptionResponse toResponse(Option option);

    List<OptionResponse> toResponses(List<Option> options);

    @Mapping(target = "id", ignore = true)
    Option toEntity(OptionRequest request);

    @Mapping(target = "id", ignore = true)
    void update(@MappingTarget Option option, OptionRequest request);
}
