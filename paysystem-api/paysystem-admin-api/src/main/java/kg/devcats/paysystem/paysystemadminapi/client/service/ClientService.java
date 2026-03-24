package kg.devcats.paysystem.paysystemadminapi.client.service;

import jakarta.persistence.EntityNotFoundException;
import kg.devcats.paysystem.paysystemadminapi.client.mapper.ClientMapper;
import kg.devcats.paysystem.paysystemadminapi.client.payload.request.ClientBalanceChangeRequest;
import kg.devcats.paysystem.paysystemadminapi.client.payload.request.ClientCreateRequest;
import kg.devcats.paysystem.paysystemadminapi.client.payload.request.ClientUpdateRequest;
import kg.devcats.paysystem.paysystemadminapi.client.payload.response.ClientAllowedIpResponse;
import kg.devcats.paysystem.paysystemadminapi.client.payload.response.ClientResponse;
import kg.devcats.paysystem.paysystemcore.exception.payment.InsufficientBalanceException;
import kg.devcats.paysystem.paysystemcore.logging.AdminAuditOperation;
import kg.devcats.paysystem.paysystemcore.logging.LoggingContextProvider;
import kg.devcats.paysystem.paysystemcore.persistence.entity.BalanceOperationType;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Client;
import kg.devcats.paysystem.paysystemcore.persistence.entity.ClientAllowedIp;
import kg.devcats.paysystem.paysystemcore.persistence.entity.SystemLogEntity;
import kg.devcats.paysystem.paysystemcore.persistence.repository.ClientAllowedIpRepository;
import kg.devcats.paysystem.paysystemcore.persistence.repository.ClientRepository;
import kg.devcats.paysystem.paysystemcore.service.SystemLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientAllowedIpRepository clientAllowedIpRepository;
    private final ClientMapper clientMapper;
    private final PasswordEncoder passwordEncoder;
    private final SystemLogService systemLogService;
    private final LoggingContextProvider loggingContextProvider;

    private ClientResponse toResponse(Client client) {
        List<ClientAllowedIpResponse> ips = clientAllowedIpRepository
            .findByClientId(client.getId())
            .stream()
            .map(clientMapper::toIpResponse)
            .toList();
        return clientMapper.toResponse(client, ips);
    }

    public List<ClientResponse> getAllClients() {
        return clientRepository.findAllByRemovedAtIsNull()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public ClientResponse getById(Long id) {
        Client client = clientRepository.findByIdAndRemovedAtIsNull(id)
            .orElseThrow(() -> new EntityNotFoundException("Client with ID " + id + " not found"));
        return toResponse(client);
    }

    @Transactional
    public ClientResponse createClient(ClientCreateRequest request) {
        String actor = loggingContextProvider.resolveActor();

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

        if (request.allowedIps() != null && !request.allowedIps().isEmpty()) {
            List<ClientAllowedIp> ips = request.allowedIps().stream()
                .map(ip -> {
                    ClientAllowedIp entity = new ClientAllowedIp();
                    entity.setClientId(client.getId());
                    entity.setIpAddress(ip);
                    entity.setActive(true);
                    entity.setCreatedAt(LocalDateTime.now());
                    return entity;
                })
                .toList();
            clientAllowedIpRepository.saveAll(ips);
        }

        systemLogService.save(SystemLogEntity.builder()
            .operation(AdminAuditOperation.ADMIN_CLIENT_CREATE.name())
            .message("Client created: " + client.getName())
            .actor(actor)
            .clientId(client.getId())
            .build());

        return toResponse(client);
    }

    @Transactional
    public ClientResponse updateClient(Long id, ClientUpdateRequest request) {
        String actor = loggingContextProvider.resolveActor();

        Client client = clientRepository.findByIdAndRemovedAtIsNull(id)
            .orElseThrow(() -> new EntityNotFoundException("Client with ID " + id + " not found"));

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

        if (request.addAllowedIps() != null && !request.addAllowedIps().isEmpty()) {
            List<ClientAllowedIp> newIps = request.addAllowedIps().stream()
                .map(ip -> {
                    ClientAllowedIp entity = new ClientAllowedIp();
                    entity.setClientId(client.getId());
                    entity.setIpAddress(ip);
                    entity.setActive(true);
                    entity.setCreatedAt(LocalDateTime.now());
                    return entity;
                })
                .toList();
            clientAllowedIpRepository.saveAll(newIps);
        }

        if (request.removeAllowedIpIds() != null && !request.removeAllowedIpIds().isEmpty()) {
            List<ClientAllowedIp> existing = clientAllowedIpRepository.findByClientId(client.getId());
            List<ClientAllowedIp> toDelete = existing.stream()
                .filter(ip -> request.removeAllowedIpIds().contains(ip.getId()))
                .toList();
            clientAllowedIpRepository.deleteAll(toDelete);
        }

        if (request.updateAllowedIps() != null && !request.updateAllowedIps().isEmpty()) {
            Map<Long, Boolean> updateMap = request.updateAllowedIps().stream()
                .collect(Collectors.toMap(
                    ClientUpdateRequest.UpdateAllowedIpRequest::id,
                    ClientUpdateRequest.UpdateAllowedIpRequest::active
                ));

            List<ClientAllowedIp> existing = clientAllowedIpRepository.findByClientId(client.getId());
            existing.forEach(ip -> {
                if (updateMap.containsKey(ip.getId())) {
                    ip.setActive(updateMap.get(ip.getId()));
                }
            });
            clientAllowedIpRepository.saveAll(existing);
        }

        systemLogService.save(SystemLogEntity.builder()
            .operation(AdminAuditOperation.ADMIN_CLIENT_UPDATE.name())
            .message("Client updated: " + client.getName())
            .actor(actor)
            .clientId(client.getId())
            .build());

        return toResponse(client);
    }

    @Transactional
    public void updateBalance(Long clientId, ClientBalanceChangeRequest request) {
        String actor = loggingContextProvider.resolveActor();

        Client client = clientRepository.findActiveClientWithLock(clientId)
            .orElseThrow(() -> new EntityNotFoundException("Client with ID " + clientId + " not found"));

        BigDecimal newBalance;

        if (request.type() == BalanceOperationType.WITHDRAWAL) {
            newBalance = client.getBalance().subtract(request.amount());
        } else {
            newBalance = client.getBalance().add(request.amount());
        }

        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientBalanceException("Insufficient funds");
        }

        client.setBalance(newBalance);
        clientRepository.save(client);

        systemLogService.save(SystemLogEntity.builder()
            .operation(AdminAuditOperation.ADMIN_CLIENT_BALANCE_UPDATE.name())
            .message("Client balance " + request.type() + " new balance: " + newBalance + " comments " + request.comment())
            .actor(actor)
            .clientId(clientId)
            .build());
    }

    @Transactional
    public void deleteClient(Long id) {
        String actor = loggingContextProvider.resolveActor();

        Client client = clientRepository.findByIdAndRemovedAtIsNull(id)
            .orElseThrow(() -> new EntityNotFoundException("Client with ID " + id + " not found"));

        client.setRemovedAt(LocalDateTime.now());

        systemLogService.save(SystemLogEntity.builder()
            .operation(AdminAuditOperation.ADMIN_CLIENT_DELETE.name())
            .message("Client deleted: " + client.getName())
            .actor(actor)
            .clientId(id)
            .build());
    }
}