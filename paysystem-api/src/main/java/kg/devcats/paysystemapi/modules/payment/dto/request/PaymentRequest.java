package kg.devcats.paysystemapi.modules.payment.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonProperty;

public record PaymentRequest(
        @JsonProperty("payment_clientId")
        @NotNull(message = "payment.clientId is required")
        Long clientId,

        @JsonProperty("payment_serviceId")
        @NotNull(message = "payment.serviceId is required")
        Long serviceId,

        @JsonProperty("payment_requisite")
        @NotBlank(message = "requisite is required")
        @Size(min = 2, max = 20, message = "The requisite must be from 2 to 20 characters")
        String requisite,

        @JsonProperty("payment_amount")
        @NotNull(message = "payment.amount is required")
        @DecimalMin(value = "0.01", message = "amount must be greater than 0")
        @Digits(integer = 17, fraction = 2, message = "amount format is invalid")
        BigDecimal amount
) {}
