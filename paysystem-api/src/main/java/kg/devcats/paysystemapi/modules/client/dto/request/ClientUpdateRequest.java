package kg.devcats.paysystemapi.modules.client.dto.request;

import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ClientUpdateRequest(

        String name,

        String password,

        @PositiveOrZero
        BigDecimal balance,

        Boolean isBlocked
) {}