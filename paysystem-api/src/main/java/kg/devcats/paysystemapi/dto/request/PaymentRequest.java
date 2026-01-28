package kg.devcats.paysystemapi.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PaymentRequest(
        @NotNull(message = "payment_clientId is required")
        Long clientId,

        @NotNull(message = "payment_serviceId is required")
        Long serviceId,

        @NotBlank(message = "payment_requisite is required")
        @Size(min = 2, max = 20, message = "The requisite must be from 2 to 20 characters.")
        String requisite,

        @NotNull(message = "payment_amount is required")
        @DecimalMin(value = "0.01", message = "amount must be greater than 0")
        @Digits(integer = 17, fraction = 2, message = "amount format is invalid")
        BigDecimal amount
) {}