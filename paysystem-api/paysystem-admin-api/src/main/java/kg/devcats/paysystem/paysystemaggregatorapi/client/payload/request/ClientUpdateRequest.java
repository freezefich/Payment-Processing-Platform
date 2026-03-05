package kg.devcats.paysystem.paysystemaggregatorapi.client.payload.request;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ClientUpdateRequest(

        @Size(min = 2, max = 100, message = "Client name must be between 2 and 100 characters")
        String name,

        @Size(min = 6, message = "Password must be at least 6 characters long")
        String password,

        @PositiveOrZero(message = "Balance cannot be negative")
        BigDecimal balance,

        Boolean isBlocked
) {}