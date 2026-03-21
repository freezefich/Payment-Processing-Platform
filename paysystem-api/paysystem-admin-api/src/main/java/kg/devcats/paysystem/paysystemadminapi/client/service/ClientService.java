package kg.devcats.paysystem.paysystemadminapi.client.service;

import kg.devcats.paysystem.paysystemadminapi.client.mapper.ClientMapper;
import kg.devcats.paysystem.paysystemadminapi.client.payload.request.ClientCreateRequest;
import kg.devcats.paysystem.paysystemadminapi.client.payload.request.ClientUpdateRequest;
import kg.devcats.paysystem.paysystemadminapi.client.payload.response.ClientResponse;
import kg.devcats.paysystem.paysystemcore.exception.client.ClientNotFoundException;
import kg.devcats.paysystem.paysystemcore.exception.payment.InvalidAmountException;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Client;
import kg.devcats.paysystem.paysystemcore.persistence.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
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

    public List<ClientResponse> getAllClients() {
        return clientRepository.findAllByRemovedAtIsNull()
                .stream()
                .map(clientMapper::toResponse)
                .toList();
    }

    public ClientResponse getById(Long id) {
        Client client = clientRepository.findByIdAndRemovedAtIsNull(id)
                .orElseThrow(() -> new ClientNotFoundException("Client with ID " + id + " not found"));
        return clientMapper.toResponse(client);
    }

    @Transactional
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
    public ClientResponse updateClient(Long id, ClientUpdateRequest request) {

        Client client = clientRepository.findByIdAndRemovedAtIsNull(id)
                .orElseThrow(() -> new ClientNotFoundException("Client not found"));

        if (request.name() != null) {
            client.setName(request.name());
        }

        if (request.password() != null) {
            client.setPassword(passwordEncoder.encode(request.password()));
        }

        if (request.balance() != null) {
            if (request.balance().compareTo(BigDecimal.ZERO) < 0) {
                throw new InvalidAmountException("Balance cannot be negative");
            }
            client.setBalance(request.balance());
        }

        if (request.isBlocked() != null) {
            client.setBlocked(request.isBlocked());
        }

        return clientMapper.toResponse(client);
    }

    @Transactional
    public void deleteClient(Long id) {

        Client client = clientRepository.findByIdAndRemovedAtIsNull(id)
                .orElseThrow(() -> new ClientNotFoundException("Client not found"));

        client.setRemovedAt(LocalDateTime.now());
    }
}