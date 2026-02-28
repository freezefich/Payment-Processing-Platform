package kg.devcats.paysystem.paysystemaggregatorapi.client.service;

import kg.devcats.paysystem.paysystemaggregatorapi.client.payload.response.ClientResponse;
import kg.devcats.paysystem.paysystemaggregatorapi.client.mapper.ClientMapper;
import kg.devcats.paysystem.paysystemcore.persistence.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    public List<ClientResponse> getAllClients() {
        return clientRepository.findAllByRemovedAtIsNull()
                .stream()
                .map(clientMapper::toResponse)
                .toList();
    }
}