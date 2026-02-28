package kg.devcats.paysystem.paysystemaggregatorapi.service.contoller;

import kg.devcats.paysystem.paysystemaggregatorapi.service.payload.response.ServiceResponse;
import kg.devcats.paysystem.paysystemaggregatorapi.service.service.ServiceCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServiceCatalogController {

    private final ServiceCatalogService providerService;

    @GetMapping
    public ResponseEntity<List<ServiceResponse>> getServices() {
        return ResponseEntity.ok(providerService.getAllServices());
    }
}