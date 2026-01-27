package kg.devcats.paysystemapi.controller.api;

import jakarta.validation.Valid;
import kg.devcats.paysystemapi.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.service.PaymentServiceAPI;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentServiceAPI service;

    public PaymentController(PaymentServiceAPI service) {
        this.service = service;
    }
    @PostMapping
    public PaymentResponse createPayment(@Valid @RequestBody PaymentRequest paymentRequest) {
        return service.createPayment(paymentRequest);
    }
}
