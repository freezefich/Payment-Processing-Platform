package kg.devcats.paysystemapi.modules.service.service;

import kg.devcats.paysystemapi.modules.service.dto.request.ServiceCreateRequest;
import kg.devcats.paysystemapi.modules.service.dto.request.ServiceUpdateRequest;
import kg.devcats.paysystemapi.modules.service.dto.response.ServiceResponse;

import java.util.List;

public interface ServiceCatalogService {

    List<ServiceResponse> getAllServices();

    ServiceResponse getById(Long id);

    ServiceResponse create(ServiceCreateRequest request);

    ServiceResponse update(Long id, ServiceUpdateRequest request);

    void delete(Long id);
}