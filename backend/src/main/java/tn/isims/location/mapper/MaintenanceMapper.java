package tn.isims.location.mapper;

import org.mapstruct.*;
import tn.isims.location.dto.request.MaintenanceRequest;
import tn.isims.location.dto.response.MaintenanceResponse;
import tn.isims.location.entities.Maintenance;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MaintenanceMapper {
    @Mapping(target = "vehiculeId", source = "vehicule.id")
    @Mapping(target = "immatriculation", source = "vehicule.immatriculation")
    MaintenanceResponse toResponse(Maintenance maintenance);

    List<MaintenanceResponse> toResponses(List<Maintenance> maintenances);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicule", ignore = true)
    Maintenance toEntity(MaintenanceRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicule", ignore = true)
    void update(@MappingTarget Maintenance maintenance, MaintenanceRequest request);
}
