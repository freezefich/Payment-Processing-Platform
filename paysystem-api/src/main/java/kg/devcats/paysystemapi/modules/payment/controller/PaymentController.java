package kg.devcats.paysystemapi.modules.payment.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import kg.devcats.paysystemapi.modules.payment.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentStatusResponse;
import kg.devcats.paysystemapi.modules.payment.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@Validated
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest paymentRequest) {
        PaymentResponse payment = service.createPayment(paymentRequest);
        return new ResponseEntity<>(payment, HttpStatus.CREATED);
    }

    @GetMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'INCIDENT_MANAGER')")
    public PaymentStatusResponse getPaymentStatus(@PathVariable @Positive Long id) {
        return service.getPaymentStatus(id);
    }

    @PostMapping("/{id}/process")
    @PreAuthorize("hasAnyRole('ADMIN', 'INCIDENT_MANAGER')")
    public ResponseEntity<PaymentResponse> processPayment(@PathVariable @Positive Long id) {
        PaymentResponse payment = service.processPayment(id);
        return ResponseEntity.ok(payment);
    }

    @PostMapping("/direct")
    public ResponseEntity<PaymentStatusResponse> createAndProcessPayment(@Valid @RequestBody PaymentRequest request) {
        PaymentStatusResponse payment = service.executePayment(request);
        return new ResponseEntity<>(payment, HttpStatus.OK);
    }
}
