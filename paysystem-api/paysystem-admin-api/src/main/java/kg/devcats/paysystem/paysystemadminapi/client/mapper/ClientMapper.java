package kg.devcats.paysystem.paysystemadminapi.client.mapper;

import kg.devcats.paysystem.paysystemadminapi.client.payload.response.ClientAllowedIpResponse;
import kg.devcats.paysystem.paysystemadminapi.client.payload.response.ClientResponse;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Client;
import kg.devcats.paysystem.paysystemcore.persistence.entity.ClientAllowedIp;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ClientMapper {

    ClientAllowedIpResponse toIpResponse(ClientAllowedIp ip);

    default ClientResponse toResponse(Client client, List<ClientAllowedIpResponse> allowedIps) {
        return new ClientResponse(
                client.getId(),
                client.getName(),
                client.getUsername(),
                client.getBalance(),
                client.isBlocked(),
                client.getCreatedAt(),
                client.getUpdatedAt(),
                allowedIps
        );
    }
}
