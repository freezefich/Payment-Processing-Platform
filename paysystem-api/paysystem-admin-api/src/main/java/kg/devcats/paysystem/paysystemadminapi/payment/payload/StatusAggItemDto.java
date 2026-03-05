package kg.devcats.paysystem.paysystemadminapi.payment.payload;

import java.math.BigDecimal;

public record StatusAggItemDto(
        String status,
        Long count,
        BigDecimal sum
) {}
