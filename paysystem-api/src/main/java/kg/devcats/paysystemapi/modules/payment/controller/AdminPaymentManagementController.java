package kg.devcats.paysystemapi.modules.payment.controller;

import jakarta.validation.constraints.Positive;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentFinalizeResponse;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.modules.payment.service.AdminPaymentManagementService;
import kg.devcats.paysystemapi.modules.payment.service.PaymentManagementService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/admin/payments")
public class AdminPaymentManagementController {

    private final PaymentManagementService paymentManagementService;

    public AdminPaymentManagementController(AdminPaymentManagementService paymentManagementService) {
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
}

