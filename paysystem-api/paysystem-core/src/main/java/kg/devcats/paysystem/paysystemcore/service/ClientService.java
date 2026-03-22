package kg.devcats.paysystem.paysystemcore.service;

import kg.devcats.paysystem.paysystemcore.persistence.repository.ClientRepository;
import org.springframework.stereotype.Service;

@Service("coreClientService")
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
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
