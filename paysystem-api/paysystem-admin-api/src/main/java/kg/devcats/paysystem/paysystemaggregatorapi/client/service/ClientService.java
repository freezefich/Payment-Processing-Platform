package kg.devcats.paysystem.paysystemaggregatorapi.client.service;

import kg.devcats.paysystem.paysystemaggregatorapi.client.payload.request.ClientCreateRequest;
import kg.devcats.paysystem.paysystemaggregatorapi.client.payload.request.ClientUpdateRequest;
import kg.devcats.paysystem.paysystemaggregatorapi.client.payload.response.ClientResponse;
import kg.devcats.paysystem.paysystemaggregatorapi.client.mapper.ClientMapper;
import kg.devcats.paysystem.paysystemcore.exception.EntityNotFoundException;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Client;
import kg.devcats.paysystem.paysystemcore.persistence.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;
    private final PasswordEncoder passwordEncoder;

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<ClientResponse> getAllClients() {
        return clientRepository.findAll()
                .stream()
                .filter(client -> client.getRemovedAt() == null)
                .map(clientMapper::toResponse)
                .toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ClientResponse getById(Long id) {
        Client client = clientRepository.findByIdAndRemovedAtIsNull(id)
                .orElseThrow(() -> new EntityNotFoundException("Client with ID " + id + " not found"));
        return clientMapper.toResponse(client);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ClientResponse createClient(ClientCreateRequest request) {

        if (clientRepository.existsByUsernameAndRemovedAtIsNull(request.username())) {
            throw new RuntimeException("Username already exists");
        }

        Client client = new Client();
        client.setName(request.name());
        client.setUsername(request.username());
        client.setPassword(passwordEncoder.encode(request.password()));
        client.setBalance(
                request.initialBalance() != null
                        ? request.initialBalance()
                        : BigDecimal.ZERO
        );
        client.setBlocked(false);

        clientRepository.save(client);

        return clientMapper.toResponse(client);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ClientResponse updateClient(Long id, ClientUpdateRequest request) {

        Client client = clientRepository.findByIdAndRemovedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        if (request.name() != null) {
            client.setName(request.name());
        }

        if (request.password() != null) {
            client.setPassword(passwordEncoder.encode(request.password()));
        }

        if (request.balance() != null) {
            if (request.balance().compareTo(BigDecimal.ZERO) < 0) {
                throw new RuntimeException("Balance cannot be negative");
            }
            client.setBalance(request.balance());
        }

        if (request.isBlocked() != null) {
            client.setBlocked(request.isBlocked());
        }

        return clientMapper.toResponse(client);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteClient(Long id) {

        Client client = clientRepository.findByIdAndRemovedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        client.setRemovedAt(LocalDateTime.now());
    }
}