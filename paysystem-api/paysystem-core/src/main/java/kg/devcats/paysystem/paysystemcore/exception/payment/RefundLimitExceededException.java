package kg.devcats.paysystem.paysystemcore.exception.payment;

import kg.devcats.paysystem.paysystemcore.exception.CoreException;
import kg.devcats.paysystem.paysystemcore.exception.ErrorCode;


public class RefundLimitExceededException extends CoreException {
    public RefundLimitExceededException(String message) {
        super(ErrorCode.REFUND_LIMIT_EXCEEDED, message);
    }
    @Override
    public String toString() {
        return "AggregatorApiException{code='REFUND_LIMIT_EXCEEDED', message='" + getMessage() + "'}";
    }
}