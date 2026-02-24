package kg.devcats.paysystemapi.modules.payment.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import kg.devcats.paysystemapi.modules.payment.dto.request.RefundRequest;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentFinalizeResponse;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentStatusResponse;
import kg.devcats.paysystemapi.modules.payment.service.AdminPaymentManagementService;
import kg.devcats.paysystemapi.modules.payment.service.PaymentManagementService;
import kg.devcats.paysystemapi.modules.payment.service.PaymentProcessingService;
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
public class AdminPaymentManagementController {

    private final PaymentManagementService paymentManagementService;
    private final PaymentProcessingService paymentProcessingService;

    public AdminPaymentManagementController(AdminPaymentManagementService paymentManagementService, PaymentProcessingService paymentProcessingService) {
        this.paymentManagementService = paymentManagementService;
        this.paymentProcessingService = paymentProcessingService;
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
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<PaymentStatusResponse> refund(
            @PathVariable("id") Long id,
            @Valid @RequestBody RefundRequest request
    ) {
        PaymentStatusResponse resp = paymentProcessingService.refundPayment(id, request.reason());
        return ResponseEntity.ok(resp);
    }
}

