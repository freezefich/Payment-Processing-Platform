package kg.devcats.paysystem.paysystemaggregatorapi.account.payload.request;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record UpdateAccountRequest(
        @Size(min = 2, max = 255, message = "Full name must be between 2 and 255 characters")
        String fullName,

        @PositiveOrZero(message = "Balance cannot be negative")
        BigDecimal balance,

        Boolean enabled
) {}