package kg.devcats.paysystemapi.modules.report.dto;

import java.time.OffsetDateTime;

public record PaymentStatusHistoryDto(
        OffsetDateTime time,
        String actor,
        String transition
) {}
