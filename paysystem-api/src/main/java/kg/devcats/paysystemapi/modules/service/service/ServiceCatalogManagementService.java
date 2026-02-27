package kg.devcats.paysystemapi.modules.service.service;

import kg.devcats.paysystemapi.common.exception.EntityNotFoundException;
import kg.devcats.paysystemapi.modules.service.dto.request.ServiceCreateRequest;
import kg.devcats.paysystemapi.modules.service.dto.request.ServiceUpdateRequest;
import kg.devcats.paysystemapi.modules.service.dto.response.ServiceResponse;
import kg.devcats.paysystemapi.modules.service.mapper.ServiceMapper;
import kg.devcats.paysystemapi.persistence.entity.ServiceEntity;
import kg.devcats.paysystemapi.persistence.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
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
                .orElseThrow(() -> new EntityNotFoundException("Service with ID " + id + " not found"));
        return serviceMapper.toResponse(entity);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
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
    @PreAuthorize("hasRole('ADMIN')")
    public ServiceResponse update(Long id, ServiceUpdateRequest request) {

        ServiceEntity entity = serviceRepository.findByIdAndRemovedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Service not found"));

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
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {

        ServiceEntity entity = serviceRepository.findByIdAndRemovedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Service not found"));

        entity.setRemovedAt(LocalDateTime.now());
    }
}