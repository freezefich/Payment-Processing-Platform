package kg.devcats.paysystemapi.service;

import kg.devcats.paysystemapi.dto.response.ServiceResponse;
import java.util.List;

public interface ProviderService {
    List<ServiceResponse> getAllServices();
}