package kg.devcats.paysystem.paysystemaggregatorapi.account.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreateAccountRequest(
        @NotNull(message = "serviceId is mandatory")
        Long serviceId,

        @NotBlank(message = "requisite is mandatory")
        @Size(min = 3, max = 50, message = "Requisite must be between 3 and 50 characters")
        String requisite,

        @Size(min = 2, max = 255, message = "Full name must be between 2 and 255 characters")
        String fullName,

        @PositiveOrZero(message = "balance cannot be negative")
        BigDecimal balance
) {}