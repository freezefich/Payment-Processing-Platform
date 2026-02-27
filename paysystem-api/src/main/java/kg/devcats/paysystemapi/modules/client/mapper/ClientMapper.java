package kg.devcats.paysystemapi.modules.client.mapper;

import kg.devcats.paysystemapi.modules.client.dto.response.ClientResponse;
import kg.devcats.paysystemapi.persistence.entity.Client;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", imports = java.time.LocalDateTime.class)
public interface ClientMapper {
    @Mapping(source = "blocked", target = "isBlocked")
    ClientResponse toResponse(Client client);
}


