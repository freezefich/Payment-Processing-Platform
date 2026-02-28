package kg.devcats.paysystem.paysystemaggregatorapi.payment.payload;

import java.math.BigDecimal;

public record StatusAggItemDto(
        String status,
        Long count,
        BigDecimal sum
) {}
