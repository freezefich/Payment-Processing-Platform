package kg.devcats.paysystem.paysystemadminapi.client.controller;

import jakarta.validation.Valid;
import kg.devcats.paysystem.paysystemadminapi.client.payload.request.ClientBalanceChangeRequest;
import kg.devcats.paysystem.paysystemadminapi.client.payload.request.ClientCreateRequest;
import kg.devcats.paysystem.paysystemadminapi.client.payload.request.ClientUpdateRequest;
import kg.devcats.paysystem.paysystemadminapi.client.payload.response.ClientResponse;
import kg.devcats.paysystem.paysystemadminapi.client.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<ClientResponse>> getAllClients() {
        return ResponseEntity.ok(clientService.getAllClients());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ClientResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClientResponse> createClient(
            @Valid @RequestBody ClientCreateRequest request
    ) {
        return ResponseEntity.ok(clientService.createClient(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClientResponse> updateClient(
            @PathVariable Long id,
            @Valid @RequestBody ClientUpdateRequest request
    ) {
        return ResponseEntity.ok(clientService.updateClient(id, request));
    }

    @PostMapping("/{id}/balance")
    public ResponseEntity<Void> updateBalance(
        @PathVariable Long id,
        @RequestBody ClientBalanceChangeRequest request
    ) {
        clientService.updateBalance(id, request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }
}