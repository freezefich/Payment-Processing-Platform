package kg.devcats.paysystem.paysystemaggregatorapi.controller;

import kg.devcats.paysystem.paysystemaggregatorapi.payload.response.PaymentCommissionResponse;
import kg.devcats.paysystem.paysystemaggregatorapi.service.PaymentCommissionSyncService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/payments")
public class PaymentCommissionSyncController {

    private final PaymentCommissionSyncService commissionSyncService;

    public PaymentCommissionSyncController(PaymentCommissionSyncService commissionSyncService) {
        this.commissionSyncService = commissionSyncService;
    }

    @GetMapping("/commissions")
    public Page<PaymentCommissionResponse> getPaymentsByDate(@RequestParam LocalDate date,
                                                            @PageableDefault(size = 500, sort = "createdAt") Pageable pageable) {
        Page<PaymentCommissionResponse> allSuccessPayments = commissionSyncService.findAllSuccessPayments(date, pageable);
        return allSuccessPayments;
    }
}