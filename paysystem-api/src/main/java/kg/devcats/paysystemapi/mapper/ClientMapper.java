package kg.devcats.paysystemapi.mapper;

import kg.devcats.paysystemapi.dto.response.ClientResponse;
import kg.devcats.paysystemapi.entity.Client;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;
import java.util.Objects;

@Mapper(componentModel = "spring", imports = java.time.LocalDateTime.class)
public interface ClientMapper {
    ClientResponse toResponse(Client client);
}


