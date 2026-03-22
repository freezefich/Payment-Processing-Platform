package kg.devcats.paysystem.paysystemcore.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    PAYMENT_NOT_FOUND(HttpStatus.NOT_FOUND),
    SERVICE_NOT_FOUND(HttpStatus.BAD_REQUEST),
    ACCOUNT_NOT_FOUND(HttpStatus.BAD_REQUEST),
    CLIENT_NOT_FOUND(HttpStatus.BAD_REQUEST),
    USER_NOT_FOUND(HttpStatus.BAD_REQUEST),
    INVALID_AMOUNT(HttpStatus.BAD_REQUEST),
    INSUFFICIENT_BALANCE(HttpStatus.BAD_REQUEST),
    CANNOT_PROCESS_PAYMENT(HttpStatus.BAD_REQUEST),
    PAYMENT_ACCESS_DENIED(HttpStatus.FORBIDDEN),
    INVALID_PAYMENT_STATUS(HttpStatus.BAD_REQUEST),
    REFUND_LIMIT_EXCEEDED(HttpStatus.BAD_REQUEST),
    CLIENT_NOT_AUTHENTICATED(HttpStatus.UNAUTHORIZED),
    INVALID_PASSWORD(HttpStatus.BAD_REQUEST),
    EMAIL_ALREADY_EXISTS(HttpStatus.BAD_REQUEST);

    private HttpStatus status;

    ErrorCode(HttpStatus status) {
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
