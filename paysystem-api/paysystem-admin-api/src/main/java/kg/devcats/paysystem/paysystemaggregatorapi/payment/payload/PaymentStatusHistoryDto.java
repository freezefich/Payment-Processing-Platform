package kg.devcats.paysystem.paysystemaggregatorapi.payment.payload;

import java.time.OffsetDateTime;

public record PaymentStatusHistoryDto(
        OffsetDateTime time,
        String actor,
        String transition
) {}
