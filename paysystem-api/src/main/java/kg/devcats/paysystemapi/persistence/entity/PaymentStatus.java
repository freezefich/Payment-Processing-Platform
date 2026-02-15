package kg.devcats.paysystemapi.persistence.entity;

public enum PaymentStatus {
    CREATED,
    IN_PROGRESS,
    SUCCESS,
    NOT_FOUND,
    FAILED,
    EXPIRED,
    REFUND_IN_PROGRESS,
    REFUNDED,
    REFUND_FAILED
}
