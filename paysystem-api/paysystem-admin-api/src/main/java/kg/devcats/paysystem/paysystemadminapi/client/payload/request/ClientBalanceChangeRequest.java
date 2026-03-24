package kg.devcats.paysystem.paysystemadminapi.client.payload.request;

import kg.devcats.paysystem.paysystemcore.persistence.entity.BalanceOperationType;

import java.math.BigDecimal;

public record ClientBalanceChangeRequest(
    BalanceOperationType type,
    BigDecimal amount,
    String comment) {
}
