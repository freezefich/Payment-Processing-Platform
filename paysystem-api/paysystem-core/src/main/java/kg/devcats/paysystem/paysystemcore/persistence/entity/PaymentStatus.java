package kg.devcats.paysystem.paysystemcore.persistence.entity;

public enum PaymentStatus {
    CREATED,
    IN_PROGRESS,
    SUCCESS,
    FAILED,
    EXPIRED,
    REFUND_IN_PROGRESS,
    REFUNDED,
    REFUND_FAILED
}
