package kg.devcats.paysystem.paysystemaggregatorapi.payment.payload;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentReportRowDto(
        Long id,
        LocalDateTime createdAt,
        String clientUsername,
        String serviceName,
        String requisite,
        BigDecimal amount,
        String status,
        LocalDateTime finalizedAt
) {}

