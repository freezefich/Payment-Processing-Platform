package kg.devcats.paysystemapi.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PaymentRequest(
        @NotNull(message = "payment.clientId is required")
        Long clientId,
        @NotNull(message = "payment.serviceId is required")
        Long serviceId,
        @NotBlank(message = "payment.requisite is required")
        @Size(min = 2, max = 20, message = "The requisite must be from 2 to 20 characters")
        String requisite,
        @NotNull(message = "payment.amount is required")
        @DecimalMin(value = "0.01", message = "amount must be greater than 0")
        @Digits(integer = 17, fraction = 2, message = "amount format is invalid")
        BigDecimal amount,
        @NotBlank(message = "payment.idempotencyKey is required")
        @Size(min = 1, max = 100)
        String idempotencyKey
) {}