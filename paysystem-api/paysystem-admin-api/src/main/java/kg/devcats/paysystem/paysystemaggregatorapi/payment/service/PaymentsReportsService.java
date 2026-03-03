package kg.devcats.paysystem.paysystemaggregatorapi.payment.service;

import kg.devcats.paysystem.paysystemaggregatorapi.payment.payload.PaymentReportRowDto;
import kg.devcats.paysystem.paysystemaggregatorapi.payment.payload.PaymentStatusHistoryDto;
import kg.devcats.paysystem.paysystemaggregatorapi.payment.payload.PaymentsAggDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.servlet.http.HttpServletResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface PaymentsReportsService {

    Page<PaymentReportRowDto> list(
            LocalDateTime dateFrom,
            LocalDateTime dateTo,
            String status,
            Long serviceId,
            Long clientId,
            String requisite,
            BigDecimal amountFrom,
            BigDecimal amountTo,
            Pageable pageable
    );

    PaymentsAggDto aggregate();

    List<PaymentStatusHistoryDto> statusHistory(Long paymentId);

    void exportCsv(
            LocalDateTime dateFrom,
            LocalDateTime dateTo,
            String status,
            Long serviceId,
            Long clientId,
            String requisite,
            BigDecimal amountFrom,
            BigDecimal amountTo,
            HttpServletResponse response
    ) throws Exception;

    void exportXlsx(
            LocalDateTime dateFrom,
            LocalDateTime dateTo,
            String status,
            Long serviceId,
            Long clientId,
            String requisite,
            BigDecimal amountFrom,
            BigDecimal amountTo,
            HttpServletResponse response
    ) throws Exception;
}