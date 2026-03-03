package kg.devcats.paysystem.paysystemaggregatorapi.client.payload.request;

import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ClientUpdateRequest(

        String name,

        String password,

        @PositiveOrZero
        BigDecimal balance,

        Boolean isBlocked
) {}
