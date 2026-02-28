package kg.devcats.paysystem.paysystemaggregatorapi.service.service;

import kg.devcats.paysystem.paysystemaggregatorapi.service.payload.response.ServiceResponse;
import java.util.List;

public interface ServiceCatalogService {
    List<ServiceResponse> getAllServices();
}