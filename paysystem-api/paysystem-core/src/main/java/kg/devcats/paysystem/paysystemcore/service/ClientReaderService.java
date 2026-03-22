package kg.devcats.paysystem.paysystemcore.service;

import kg.devcats.paysystem.paysystemcore.persistence.repository.ClientRepository;
import org.springframework.stereotype.Service;

@Service
public class ClientReaderService {

    private final ClientRepository clientRepository;

    public ClientReaderService(ClientRepository clientRepository) {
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
