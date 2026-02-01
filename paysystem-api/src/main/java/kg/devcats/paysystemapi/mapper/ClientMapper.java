package kg.devcats.paysystemapi.mapper;

import kg.devcats.paysystemapi.dto.response.ClientResponse;
import kg.devcats.paysystemapi.entity.Client;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    public ClientResponse toResponse(Client client) {
        return ClientResponse.builder()
                .id(client.getId())
                .name(client.getName())
                .username(client.getUsername())
                .balance(client.getBalance())
                .isBlocked(client.isBlocked())
                .createdAt(client.getCreatedAt())
                .updatedAt(client.getUpdatedAt())
                .build();
    }
}
