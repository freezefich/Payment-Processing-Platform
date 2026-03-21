package kg.devcats.paysystem.paysystemcore.exception.payment;

import kg.devcats.paysystem.paysystemcore.exception.ErrorCode;
import kg.devcats.paysystem.paysystemcore.exception.CoreException;

public class InvalidAmountException extends CoreException {

    public InvalidAmountException(String message) {
        super(ErrorCode.PAYMENT_ACCESS_DENIED, message);
    }

    @Override
    public String toString() {
        return "AggregatorApiException{code='PAYMENT_ACCESS_DENIED', message='" + getMessage() + "'}";
    }
}