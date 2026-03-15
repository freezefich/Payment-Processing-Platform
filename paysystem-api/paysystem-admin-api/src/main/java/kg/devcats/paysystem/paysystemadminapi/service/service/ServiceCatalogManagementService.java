package kg.devcats.paysystem.paysystemadminapi.service.service;

import kg.devcats.paysystem.paysystemadminapi.service.mapper.ServiceMapper;
import kg.devcats.paysystem.paysystemadminapi.service.payload.request.ServiceCreateRequest;
import kg.devcats.paysystem.paysystemadminapi.service.payload.request.ServiceUpdateRequest;
import kg.devcats.paysystem.paysystemadminapi.service.payload.response.ServiceResponse;
import kg.devcats.paysystem.paysystemcore.exception.service.ServiceNotFoundException;
import kg.devcats.paysystem.paysystemcore.persistence.entity.ServiceEntity;
import kg.devcats.paysystem.paysystemcore.persistence.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ServiceCatalogManagementService implements ServiceCatalogService {

    private final ServiceRepository serviceRepository;
    private final ServiceMapper serviceMapper;

    @Override
    public List<ServiceResponse> getAllServices() {
        return serviceMapper.toResponseList(
                serviceRepository.findAllByRemovedAtIsNullAndEnabledTrue()
        );
    }

    @Override
    public ServiceResponse getById(Long id) {
        ServiceEntity entity = serviceRepository.findByIdAndRemovedAtIsNull(id)
                .orElseThrow(() -> new ServiceNotFoundException("Service with ID " + id + " not found"));
        return serviceMapper.toResponse(entity);
    }

    @Override
    @Transactional
    public ServiceResponse create(ServiceCreateRequest request) {

        ServiceEntity entity = ServiceEntity.builder()
                .name(request.name())
                .enabled(request.enabled() != null ? request.enabled() : true)
                .build();

        serviceRepository.save(entity);

        return serviceMapper.toResponse(entity);
    }

    @Override
    @Transactional
    public ServiceResponse update(Long id, ServiceUpdateRequest request) {

        ServiceEntity entity = serviceRepository.findByIdAndRemovedAtIsNull(id)
                .orElseThrow(() -> new ServiceNotFoundException("Service not found"));

        if (request.name() != null) {
            entity.setName(request.name());
        }

        if (request.enabled() != null) {
            entity.setEnabled(request.enabled());
        }

        return serviceMapper.toResponse(entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {

        ServiceEntity entity = serviceRepository.findByIdAndRemovedAtIsNull(id)
                .orElseThrow(() -> new ServiceNotFoundException("Service not found"));

        entity.setRemovedAt(LocalDateTime.now());
    }
}