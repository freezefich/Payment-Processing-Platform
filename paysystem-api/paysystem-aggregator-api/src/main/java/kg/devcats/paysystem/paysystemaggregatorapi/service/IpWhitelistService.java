package kg.devcats.paysystem.paysystemaggregatorapi.service;

import kg.devcats.paysystem.paysystemcore.persistence.entity.ClientAllowedIp;
import kg.devcats.paysystem.paysystemcore.persistence.repository.ClientAllowedIpRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class IpWhitelistService {

    private final ClientAllowedIpRepository clientAllowedIpRepository;

    public IpWhitelistService(ClientAllowedIpRepository clientAllowedIpRepository) {
        this.clientAllowedIpRepository = clientAllowedIpRepository;
    }

    public boolean isAllowed(Long clientId, String ip) {
        if (clientId == null || ip == null || ip.isBlank()) {
            return false;
        }

        return clientAllowedIpRepository.existsByClientIdAndIpAddressAndActiveTrue(clientId, ip.trim());
    }

    public void addIp(Long clientId, String ip) {
        if (clientId == null || ip == null || ip.isBlank()) {
            return;
        }

        ClientAllowedIp entity = new ClientAllowedIp();
        entity.setClientId(clientId);
        entity.setIpAddress(ip.trim());
        entity.setActive(true);
        entity.setCreatedAt(LocalDateTime.now());

        clientAllowedIpRepository.save(entity);
    }

    public void deactivateIp(Long clientId, String ip) {
        if (clientId == null || ip == null || ip.isBlank()) {
            return;
        }

        clientAllowedIpRepository.findByClientIdAndIpAddress(clientId, ip.trim())
                .ifPresent(entity -> {
                    entity.setActive(false);
                    clientAllowedIpRepository.save(entity);
                });
    }

    public List<ClientAllowedIp> getAllowedIps(Long clientId) {
        return clientAllowedIpRepository.findAllByClientIdAndActiveTrue(clientId);
    }
}