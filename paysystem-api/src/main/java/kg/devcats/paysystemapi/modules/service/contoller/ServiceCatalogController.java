package kg.devcats.paysystemapi.modules.service.contoller;

import kg.devcats.paysystemapi.modules.service.dto.response.ServiceResponse;
import kg.devcats.paysystemapi.modules.service.service.ServiceCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<ServiceResponse>> getServices() {
        return ResponseEntity.ok(providerService.getAllServices());
    }
}