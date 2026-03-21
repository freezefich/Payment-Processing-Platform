package kg.devcats.paysystem.paysystemcore.exception.payment;

import kg.devcats.paysystem.paysystemcore.exception.CoreException;
import kg.devcats.paysystem.paysystemcore.exception.ErrorCode;


public class PaymentAccessDeniedException extends CoreException {
    public PaymentAccessDeniedException(String message) {
        super(ErrorCode.PAYMENT_ACCESS_DENIED, message);
    }
    @Override
    public String toString() {
        return "AggregatorApiException{code='PAYMENT_ACCESS_DENIED', message='" + getMessage() + "'}";
    }
}