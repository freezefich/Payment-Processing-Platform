package kg.devcats.paysystem.paysystemaggregatorapi.payment.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import kg.devcats.paysystem.paysystemaggregatorapi.payment.service.PaymentManagementService;
import kg.devcats.paysystem.paysystemcore.payload.request.RefundRequest;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentFinalizeResponse;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentResponse;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentStatusResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/admin/payments")
public class PaymentManagementController {

    private final PaymentManagementService paymentManagementService;

    public PaymentManagementController(PaymentManagementService paymentManagementService) {
        this.paymentManagementService = paymentManagementService;
    }

    @GetMapping
    public ResponseEntity<Page<PaymentResponse>> getAllPayments(
        @PageableDefault(size = 20, sort = "createdAt") Pageable pageable
    ) {
        Page<PaymentResponse> payments = paymentManagementService.findAll(pageable);
        return new ResponseEntity<>(payments, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPaymentById(
        @PathVariable("id") @Positive Long paymentId
    ) {
        PaymentResponse payment = paymentManagementService.findById(paymentId);
        return new ResponseEntity<>(payment, HttpStatus.OK);
    }

    @PostMapping("/{id}/finalize")
    @PreAuthorize("hasAnyRole('ADMIN', 'INCIDENT_MANAGER')")
    public ResponseEntity<PaymentFinalizeResponse> finalizePayment(
        @PathVariable("id") @Positive Long paymentId
    ) {
        PaymentFinalizeResponse response = paymentManagementService.finalizeInProgressPayment(paymentId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/{id}/refund")
    @PreAuthorize("hasAnyRole('INCIDENT_MANAGER')")
    public ResponseEntity<PaymentStatusResponse> refundPayment(
            @PathVariable @Positive Long id,
            @Valid @RequestBody RefundRequest request
    ) {
        return ResponseEntity.ok(paymentManagementService.refundPayment(id, request.reason()));
    }
}

