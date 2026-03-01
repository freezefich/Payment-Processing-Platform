package kg.devcats.paysystem.paysystemaggregatorapi.client.mapper;

import kg.devcats.paysystem.paysystemaggregatorapi.client.payload.response.ClientResponse;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Client;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", imports = java.time.LocalDateTime.class)
public interface ClientMapper {
    ClientResponse toResponse(Client client);
}


