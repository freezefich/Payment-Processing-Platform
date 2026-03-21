package kg.devcats.paysystem.paysystemcore.exception.payment;

import kg.devcats.paysystem.paysystemcore.exception.CoreException;
import kg.devcats.paysystem.paysystemcore.exception.ErrorCode;

public class InsufficientBalanceException extends CoreException {

    public InsufficientBalanceException(String message) {
        super(ErrorCode.INSUFFICIENT_BALANCE, message);
    }

    @Override
    public String toString() {
        return "AggregatorApiException{code='INSUFFICIENT_BALANCE', message='" + getMessage() + "'}";
    }

}