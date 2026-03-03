package kg.devcats.paysystem.paysystemaggregatorapi.client.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ClientCreateRequest(

        @NotBlank
        String name,

        @NotBlank
        String username,

        @NotBlank
        @Size(min = 6)
        String password,

        @PositiveOrZero
        BigDecimal initialBalance
) {}