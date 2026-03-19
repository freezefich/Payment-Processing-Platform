package kg.devcats.paysystem.paysystemaggregatorapi.service;

import kg.devcats.paysystem.paysystemcore.persistence.repository.ClientRepository;
import org.springframework.stereotype.Service;

@Service
public class ClientLookupService {

    private final ClientRepository clientRepository;

    public ClientLookupService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public Long findClientIdByUsername(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        return clientRepository
                .findByUsernameAndRemovedAtIsNullAndIsBlockedFalse(username)
                .map(client -> client.getId())
                .orElse(null);
    }
}