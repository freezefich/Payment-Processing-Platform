package kg.devcats.paysystemapi.modules.service.service;

import kg.devcats.paysystemapi.modules.service.dto.response.ServiceResponse;
import java.util.List;

public interface ServiceCatalogService {
    List<ServiceResponse> getAllServices();
}