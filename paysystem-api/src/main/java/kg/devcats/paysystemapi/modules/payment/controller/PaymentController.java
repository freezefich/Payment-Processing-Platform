package kg.devcats.paysystemapi.modules.payment.controller;

import jakarta.validation.Valid;
import kg.devcats.paysystemapi.modules.payment.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentStatusResponse;
import kg.devcats.paysystemapi.modules.payment.service.PaymentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@Slf4j
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse createPayment(@Valid @RequestBody PaymentRequest paymentRequest) {
        log.info("POST /api/payment");
        return service.createPayment(paymentRequest);
    }

    @GetMapping("/{id}/status")
    public PaymentStatusResponse getPaymentStatus(@PathVariable Long id) {
        return service.getPaymentStatus(id);
    }

    @PostMapping("/{id}/process")
    public PaymentResponse processPayment(@PathVariable Long id) {
        log.info("POST /api/payment/{}/process", id);
        return service.processPayment(id);
    }
}
