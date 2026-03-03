package kg.devcats.paysystem.paysystemaggregatorapi.account.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record CreateAccountRequest(
        @NotNull(message = "serviceId is mandatory")
        Long serviceId,

        @NotBlank(message = "requisite is mandatory")
        String requisite,

        String fullName,

        @PositiveOrZero(message = "balance cannot be negative")
        BigDecimal balance
) {}