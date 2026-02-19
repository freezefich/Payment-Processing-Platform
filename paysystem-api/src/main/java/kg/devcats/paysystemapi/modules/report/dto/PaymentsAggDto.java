package kg.devcats.paysystemapi.modules.report.dto;

import java.math.BigDecimal;
import java.util.List;

public record PaymentsAggDto(
        Long totalCount,
        BigDecimal totalSum,
        List<StatusAggItemDto> items
) {}
