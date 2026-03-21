package kg.devcats.paysystem.paysystemcore.exception.payment;

import kg.devcats.paysystem.paysystemcore.exception.CoreException;
import kg.devcats.paysystem.paysystemcore.exception.ErrorCode;

public class InvalidPaymentStatusException extends CoreException {

    public InvalidPaymentStatusException(String message) {
        super(ErrorCode.INVALID_PAYMENT_STATUS, message);
    }

    @Override
    public String toString() {
        return "AggregatorApiException{code='INVALID_PAYMENT_STATUS', message='" + getMessage() + "'}";
    }
}

