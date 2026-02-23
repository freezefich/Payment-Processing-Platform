package kg.devcats.paysystemapi.modules.payment.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import kg.devcats.paysystemapi.modules.payment.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.modules.payment.dto.request.RefundRequest;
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

@RestController
@RequestMapping("/api/payments")
@Validated
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest paymentRequest) {
        PaymentResponse payment = service.createPayment(paymentRequest);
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
    public ResponseEntity<PaymentResponse> createAndProcessPayment(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse payment = service.executePayment(request);
        return new ResponseEntity<>(payment, HttpStatus.CREATED);
    }

    @PostMapping("/{id}/refund")
    public ResponseEntity<PaymentStatusResponse> refund(@PathVariable("id") Long id,
                                                        @Valid @RequestBody RefundRequest request) {
        PaymentStatusResponse paymentStatusResponse = service.refundPayment(id, request.reason());
        return new ResponseEntity<>(paymentStatusResponse, HttpStatus.OK);
    }
}
