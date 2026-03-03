package kg.devcats.paysystem.paysystemaggregatorapi.account.payload.request;

import java.math.BigDecimal;

public record UpdateAccountRequest(
        String fullName,
        BigDecimal balance,
        Boolean enabled
) {}