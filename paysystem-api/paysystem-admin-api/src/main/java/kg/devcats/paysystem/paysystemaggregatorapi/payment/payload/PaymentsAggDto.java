package kg.devcats.paysystem.paysystemaggregatorapi.payment.payload;

import java.math.BigDecimal;
import java.util.List;

public record PaymentsAggDto(
        Long totalCount,
        BigDecimal totalSum,
        List<StatusAggItemDto> items
) {}
