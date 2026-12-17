package tn.isims.location.mapper;

import org.mapstruct.*;
import tn.isims.location.dto.request.ClientRequest;
import tn.isims.location.dto.request.RegisterRequest;
import tn.isims.location.dto.response.ClientResponse;
import tn.isims.location.entities.Client;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ClientMapper {
    ClientResponse toResponse(Client client);

    List<ClientResponse> toResponses(List<Client> clients);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "supprime", ignore = true)
    @Mapping(target = "utilisateur", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    Client toEntity(ClientRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "supprime", ignore = true)
    @Mapping(target = "utilisateur", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    Client fromRegister(RegisterRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "supprime", ignore = true)
    @Mapping(target = "utilisateur", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    void update(@MappingTarget Client client, ClientRequest request);
}
