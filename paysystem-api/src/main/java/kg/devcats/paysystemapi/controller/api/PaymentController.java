package kg.devcats.paysystemapi.controller.api;

import jakarta.validation.Valid;
import kg.devcats.paysystemapi.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.dto.response.PaymentStatusResponse;
import kg.devcats.paysystemapi.service.AccountValidationService;
import kg.devcats.paysystemapi.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentService service;
    private final PaymentService paymentService;

    public PaymentController(PaymentService service, PaymentService paymentService) {
        this.service = service;
        this.paymentService = paymentService;
    }

    @PostMapping
    public PaymentResponse createPayment(@Valid @RequestBody PaymentRequest paymentRequest) {
        return service.createPayment(paymentRequest);
    }

    @GetMapping("/{paymentId}/status")
    public ResponseEntity<PaymentStatusResponse> getPaymentStatus (@PathVariable Long paymentId) {
        PaymentStatusResponse response = paymentService.getPaymentStatus(paymentId);
        return ResponseEntity.ok(response);
    }
}
