package kg.devcats.paysystemapi.modules.service.service;

import kg.devcats.paysystemapi.modules.service.dto.response.ServiceResponse;
import kg.devcats.paysystemapi.persistence.entity.ServiceEntity;
import kg.devcats.paysystemapi.persistence.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceCatalogManagementService implements ServiceCatalogService {

    private final ServiceRepository serviceRepository;

    @Override
    public List<ServiceResponse> getAllServices() {
        List<ServiceEntity> services = serviceRepository.findAllByEnabledTrue();

        return services.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private ServiceResponse mapToResponse(ServiceEntity entity) {
        return ServiceResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .build();
    }
}