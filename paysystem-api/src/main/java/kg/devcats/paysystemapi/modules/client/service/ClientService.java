package kg.devcats.paysystemapi.modules.client.service;

import kg.devcats.paysystemapi.modules.client.dto.response.ClientResponse;
import kg.devcats.paysystemapi.modules.client.mapper.ClientMapper;
import kg.devcats.paysystemapi.persistence.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<ClientResponse> getAllClients() {
        return clientRepository.findAllByRemovedAtIsNull()
                .stream()
                .map(clientMapper::toResponse)
                .toList();
    }
}