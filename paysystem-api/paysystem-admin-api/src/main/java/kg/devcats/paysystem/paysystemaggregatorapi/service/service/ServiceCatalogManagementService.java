package kg.devcats.paysystem.paysystemaggregatorapi.service.service;

import kg.devcats.paysystem.paysystemaggregatorapi.service.payload.response.ServiceResponse;
import kg.devcats.paysystem.paysystemaggregatorapi.service.mapper.ServiceMapper;
import kg.devcats.paysystem.paysystemcore.persistence.entity.ServiceEntity;
import kg.devcats.paysystem.paysystemcore.persistence.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceCatalogManagementService implements ServiceCatalogService {

    private final ServiceRepository serviceRepository;
    private final ServiceMapper serviceMapper;

    @Override
    public List<ServiceResponse> getAllServices() {
        List<ServiceEntity> services = serviceRepository.findAllByEnabledTrue();

        return services.stream()
                .map(serviceMapper::toResponse)
                .collect(Collectors.toList());
    }
}