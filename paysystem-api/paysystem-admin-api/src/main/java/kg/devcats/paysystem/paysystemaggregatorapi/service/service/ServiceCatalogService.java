package kg.devcats.paysystem.paysystemaggregatorapi.service.service;

import kg.devcats.paysystem.paysystemaggregatorapi.service.payload.request.ServiceCreateRequest;
import kg.devcats.paysystem.paysystemaggregatorapi.service.payload.request.ServiceUpdateRequest;
import kg.devcats.paysystem.paysystemaggregatorapi.service.payload.response.ServiceResponse;
import java.util.List;

public interface ServiceCatalogService {

    List<ServiceResponse> getAllServices();

    ServiceResponse getById(Long id);

    ServiceResponse create(ServiceCreateRequest request);

    ServiceResponse update(Long id, ServiceUpdateRequest request);

    void delete(Long id);
}