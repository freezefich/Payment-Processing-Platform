package kg.devcats.paysystem.paysystemcore.exception.payment;

import kg.devcats.paysystem.paysystemcore.exception.CoreException;
import kg.devcats.paysystem.paysystemcore.exception.ErrorCode;

public class PaymentNotFoundException extends CoreException {

    public PaymentNotFoundException(String message) {
        super(ErrorCode.PAYMENT_NOT_FOUND, message);
    }

    @Override
    public String toString() {
        return "AggregatorApiException{code='PAYMENT_NOT_FOUND', message='" + getMessage() + "'}";
    }
}