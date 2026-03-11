package kg.devcats.paysystem.paysystemaggregatorapi.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import kg.devcats.paysystem.paysystemcore.payload.request.PaymentRequest;
import kg.devcats.paysystem.paysystemcore.payload.request.RefundRequest;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentResponse;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentStatusResponse;
import kg.devcats.paysystem.paysystemaggregatorapi.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest paymentRequest,
                                                            @RequestHeader(value = "Idempotency-Key",
                                                             required = false) @Positive Long idempotencyKey) {
        PaymentResponse payment = service.createPayment(paymentRequest, idempotencyKey);
        return new ResponseEntity<>(payment, HttpStatus.CREATED);
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<PaymentStatusResponse> getPaymentStatus(@PathVariable @Positive Long id) {
        PaymentStatusResponse paymentStatusResponse = service.getPaymentStatus(id);
        return new ResponseEntity<>(paymentStatusResponse, HttpStatus.OK);
    }

    @PostMapping("/{id}/process")
    public ResponseEntity<PaymentResponse> processPayment(@PathVariable @Positive Long id) {
        PaymentResponse payment = service.processPayment(id);
        return new ResponseEntity<>(payment, HttpStatus.OK);
    }

    @PostMapping("/direct")
    public ResponseEntity<PaymentStatusResponse> createAndProcessPayment(
                                                        @Valid @RequestBody PaymentRequest paymentRequest,
                                                        @RequestHeader(value = "Idempotency-Key",
                                                            required = false) @Positive Long idempotencyKey) {
        PaymentStatusResponse payment = service.createAndProcessPayment(paymentRequest, idempotencyKey);
        return new ResponseEntity<>(payment, HttpStatus.CREATED);
    }

    @PostMapping("/{id}/refund")
    public ResponseEntity<PaymentStatusResponse> refund(@PathVariable("id") Long id,
                                                        @Valid @RequestBody RefundRequest request) {
        PaymentStatusResponse paymentStatusResponse = service.refundPayment(id, request.reason());
        return new ResponseEntity<>(paymentStatusResponse, HttpStatus.OK);
    }
}
