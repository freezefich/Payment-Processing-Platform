package kg.devcats.paysystem.paysystemadminapi.service.service;

import kg.devcats.paysystem.paysystemadminapi.service.mapper.ServiceMapper;
import kg.devcats.paysystem.paysystemadminapi.service.payload.request.ServiceCreateRequest;
import kg.devcats.paysystem.paysystemadminapi.service.payload.request.ServiceUpdateRequest;
import kg.devcats.paysystem.paysystemadminapi.service.payload.response.ServiceResponse;
import kg.devcats.paysystem.paysystemcore.exception.service.ServiceNotFoundException;
import kg.devcats.paysystem.paysystemcore.logging.AdminAuditOperation;
import kg.devcats.paysystem.paysystemcore.logging.LoggingContextProvider;
import kg.devcats.paysystem.paysystemcore.persistence.entity.ServiceEntity;
import kg.devcats.paysystem.paysystemcore.persistence.entity.SystemLogEntity;
import kg.devcats.paysystem.paysystemcore.persistence.repository.ServiceRepository;
import kg.devcats.paysystem.paysystemcore.service.SystemLogService;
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
    private final SystemLogService systemLogService;
    private final LoggingContextProvider loggingContextProvider;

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
        String actor = loggingContextProvider.resolveActor();

        ServiceEntity entity = ServiceEntity.builder()
            .name(request.name())
            .enabled(request.enabled() != null ? request.enabled() : true)
            .build();

        serviceRepository.save(entity);

        systemLogService.save(SystemLogEntity.builder()
            .operation(AdminAuditOperation.ADMIN_SERVICE_CREATE.name())
            .message("Service created: " + entity.getName())
            .actor(actor)
            .serviceId(entity.getId())
            .build());

        return serviceMapper.toResponse(entity);
    }

    @Override
    @Transactional
    public ServiceResponse update(Long id, ServiceUpdateRequest request) {
        String actor = loggingContextProvider.resolveActor();

        ServiceEntity entity = serviceRepository.findByIdAndRemovedAtIsNull(id)
                .orElseThrow(() -> new ServiceNotFoundException("Service not found"));

        if (request.name() != null) {
            entity.setName(request.name());
        }
        if (request.enabled() != null) {
            entity.setEnabled(request.enabled());
        }

        systemLogService.save(SystemLogEntity.builder()
            .operation(AdminAuditOperation.ADMIN_SERVICE_UPDATE.name())
            .message("Service updated: " + entity.getName())
            .actor(actor)
            .serviceId(entity.getId())
            .build());

        return serviceMapper.toResponse(entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        String actor = loggingContextProvider.resolveActor();

        ServiceEntity entity = serviceRepository.findByIdAndRemovedAtIsNull(id)
                .orElseThrow(() -> new ServiceNotFoundException("Service not found"));

        entity.setRemovedAt(LocalDateTime.now());

        systemLogService.save(SystemLogEntity.builder()
            .operation(AdminAuditOperation.ADMIN_SERVICE_DELETE.name())
            .message("Service deleted: " + entity.getName())
            .actor(actor)
            .serviceId(entity.getId())
            .build());
    }
}