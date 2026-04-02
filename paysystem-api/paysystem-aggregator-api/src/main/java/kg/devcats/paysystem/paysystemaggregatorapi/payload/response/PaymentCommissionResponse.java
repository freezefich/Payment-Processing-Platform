package kg.devcats.paysystem.paysystemaggregatorapi.payload.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentCommissionResponse(
    Long paymentId,
    Long clientId,
    Long serviceId,
    String requisite,
    BigDecimal amount,
    String status,
    LocalDateTime createdAt,
    LocalDateTime finalizedAt) {
}
