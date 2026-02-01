package kg.devcats.paysystemapi.service.impl;

import kg.devcats.paysystemapi.dto.response.ServiceResponse;
import kg.devcats.paysystemapi.entity.ServiceEntity;
import kg.devcats.paysystemapi.repository.ServiceRepository;
import kg.devcats.paysystemapi.service.ProviderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProviderServiceImpl implements ProviderService {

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
                .serviceCode(entity.getServiceCode())
                .build();
    }
}