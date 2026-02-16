package kg.devcats.paysystemapi.modules.payment.controller;

import jakarta.validation.constraints.Positive;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentFinalizeResponse;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.modules.payment.service.AdminPaymentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/admin/payments")
public class PaymentManagementController {

    private final AdminPaymentService adminPaymentService;

    public PaymentManagementController(AdminPaymentService adminPaymentService) {
        this.adminPaymentService = adminPaymentService;
    }

    @GetMapping
    public ResponseEntity<Page<PaymentResponse>> getAllPayments(
        @PageableDefault(size = 20, sort = "createdAt") Pageable pageable
    ) {
        Page<PaymentResponse> payments = adminPaymentService.findAll(pageable);
        return new ResponseEntity<>(payments, HttpStatus.OK);
    }

    @PostMapping("/{id}/finalize")
    public ResponseEntity<PaymentFinalizeResponse> finalizePayment(
        @PathVariable("id") @Positive Long paymentId
    ) {
        PaymentFinalizeResponse response = adminPaymentService.finalizeFailed(paymentId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}

