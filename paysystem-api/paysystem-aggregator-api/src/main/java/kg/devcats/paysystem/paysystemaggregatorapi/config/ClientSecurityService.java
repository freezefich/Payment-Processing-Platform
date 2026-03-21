package kg.devcats.paysystem.paysystemaggregatorapi.config;

import kg.devcats.paysystem.paysystemcore.exception.client.ClientNotAuthenticatedException;
import kg.devcats.paysystem.paysystemcore.exception.client.ClientNotFoundException;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Client;
import kg.devcats.paysystem.paysystemcore.persistence.repository.ClientRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class ClientSecurityService {

    private final ClientRepository clientRepository;

    public ClientSecurityService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public Client getCurrentClient() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ClientNotAuthenticatedException("Not authenticated");
        }

        String username = authentication.getName();

        return clientRepository
                .findByUsernameAndRemovedAtIsNullAndIsBlockedFalse(username)
                .orElseThrow(() ->
                        new ClientNotFoundException("Client not found: " + username));
    }
}
