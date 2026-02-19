package kg.devcats.paysystemapi.modules.report.dto;

import java.math.BigDecimal;

public record StatusAggItemDto(
        String status,
        Long count,
        BigDecimal sum
) {}
