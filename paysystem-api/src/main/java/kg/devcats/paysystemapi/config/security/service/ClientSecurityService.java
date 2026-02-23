package kg.devcats.paysystemapi.config.security.service;

import kg.devcats.paysystemapi.common.exception.BadRequestException;
import kg.devcats.paysystemapi.persistence.entity.Client;
import kg.devcats.paysystemapi.persistence.repository.ClientRepository;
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
            throw new BadRequestException("Not authenticated");
        }

        String username = authentication.getName();

        return clientRepository
                .findByUsernameAndRemovedAtIsNullAndIsBlockedFalse(username)
                .orElseThrow(() ->
                        new BadRequestException("Client not found: " + username));
    }
}
