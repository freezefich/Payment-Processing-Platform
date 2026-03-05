package kg.devcats.paysystem.paysystemadminapi.service.service;

import kg.devcats.paysystem.paysystemadminapi.service.payload.request.ServiceCreateRequest;
import kg.devcats.paysystem.paysystemadminapi.service.payload.request.ServiceUpdateRequest;
import kg.devcats.paysystem.paysystemadminapi.service.payload.response.ServiceResponse;
import java.util.List;

public interface ServiceCatalogService {

    List<ServiceResponse> getAllServices();

    ServiceResponse getById(Long id);

    ServiceResponse create(ServiceCreateRequest request);

    ServiceResponse update(Long id, ServiceUpdateRequest request);

    void delete(Long id);
}