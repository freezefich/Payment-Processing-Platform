package kg.devcats.paysystemapi.modules.service.service;

import kg.devcats.paysystemapi.modules.service.dto.response.ServiceResponse;
import kg.devcats.paysystemapi.modules.service.mapper.ServiceMapper;
import kg.devcats.paysystemapi.persistence.entity.ServiceEntity;
import kg.devcats.paysystemapi.persistence.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceCatalogManagementService implements ServiceCatalogService {

    private final ServiceRepository serviceRepository;
    private final ServiceMapper serviceMapper;

    @Override
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<ServiceResponse> getAllServices() {
        List<ServiceEntity> services = serviceRepository.findAllByEnabledTrue();

        return services.stream()
                .map(serviceMapper::toResponse)
                .collect(Collectors.toList());
    }
}