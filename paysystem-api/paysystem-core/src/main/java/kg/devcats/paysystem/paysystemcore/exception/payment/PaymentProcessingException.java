package kg.devcats.paysystem.paysystemcore.exception.payment;

import kg.devcats.paysystem.paysystemcore.exception.CoreException;
import kg.devcats.paysystem.paysystemcore.exception.ErrorCode;

public class PaymentProcessingException extends CoreException {

    public PaymentProcessingException(String message) {
        super(ErrorCode.CANNOT_PROCESS_PAYMENT, message);
    }
    @Override
    public String toString() {
        return "AggregatorApiException{code='CANNOT_PROCESS_PAYMENT', message='" + getMessage() + "'}";
    }
}