package kg.devcats.paysystemapi.modules.account.dto.request;

import java.math.BigDecimal;

public record UpdateAccountRequest(
        String fullName,
        BigDecimal balance,
        Boolean enabled
) {}