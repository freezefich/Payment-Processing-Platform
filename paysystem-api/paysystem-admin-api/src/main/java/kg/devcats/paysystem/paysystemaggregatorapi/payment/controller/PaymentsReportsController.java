package kg.devcats.paysystem.paysystemaggregatorapi.payment.controller;

import jakarta.servlet.http.HttpServletResponse;
import kg.devcats.paysystem.paysystemaggregatorapi.payment.payload.PaymentReportRowDto;
import kg.devcats.paysystem.paysystemaggregatorapi.payment.payload.PaymentStatusHistoryDto;
import kg.devcats.paysystem.paysystemaggregatorapi.payment.payload.PaymentsAggDto;
import kg.devcats.paysystem.paysystemcore.exception.ReportExportException;
import kg.devcats.paysystem.paysystemaggregatorapi.payment.service.PaymentsReportsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reports/payments")
@RequiredArgsConstructor
public class PaymentsReportsController {

    private final PaymentsReportsService service;

    @GetMapping
    public Page<PaymentReportRowDto> list(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime dateFrom,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime dateTo,

            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long serviceId,

            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) String requisite,

            @RequestParam(required = false) BigDecimal amountFrom,
            @RequestParam(required = false) BigDecimal amountTo,
            Pageable pageable
    ) {
        return service.list(dateFrom, dateTo, status, serviceId, clientId, requisite, amountFrom, amountTo, pageable);
    }

    @GetMapping("/aggregations/statuses")
    public PaymentsAggDto aggregate() {
        return service.aggregate();
    }

    @GetMapping("/{paymentId}/status-history")
    public List<PaymentStatusHistoryDto> history(@PathVariable Long paymentId) {
        return service.statusHistory(paymentId);
    }

    @GetMapping("/export.csv")
    public void exportCsv(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFrom,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTo,

            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long serviceId,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) String requisite,
            @RequestParam(required = false) BigDecimal amountFrom,
            @RequestParam(required = false) BigDecimal amountTo,
            HttpServletResponse response
    ) {
        try {
            service.exportCsv(dateFrom, dateTo, status, serviceId, clientId, requisite, amountFrom, amountTo, response);
        } catch (Exception e) {
            throw new ReportExportException("CSV generation failed", e);
        }
    }

    @GetMapping("/export.xlsx")
    public void exportXlsx(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFrom,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTo,

            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long serviceId,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) String requisite,
            @RequestParam(required = false) BigDecimal amountFrom,
            @RequestParam(required = false) BigDecimal amountTo,
            HttpServletResponse response
    ) {
        try {
            service.exportXlsx(dateFrom, dateTo, status, serviceId, clientId, requisite, amountFrom, amountTo, response);
        } catch (Exception e) {
            throw new ReportExportException("Excel generation failed", e);
        }
    }
}