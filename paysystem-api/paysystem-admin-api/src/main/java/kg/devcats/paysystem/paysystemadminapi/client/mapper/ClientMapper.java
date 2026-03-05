package kg.devcats.paysystem.paysystemadminapi.client.mapper;

import kg.devcats.paysystem.paysystemadminapi.client.payload.response.ClientResponse;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Client;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", imports = java.time.LocalDateTime.class)
public interface ClientMapper {
    ClientResponse toResponse(Client client);
}


