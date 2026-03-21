package kg.devcats.paysystem.paysystemcore.exception.account;

import kg.devcats.paysystem.paysystemcore.exception.CoreException;
import kg.devcats.paysystem.paysystemcore.exception.ErrorCode;

public class AccountNotFoundException extends CoreException {

    public AccountNotFoundException(String message) {
        super(ErrorCode.ACCOUNT_NOT_FOUND, message);
    }

    @Override
    public String toString() {
        return "AggregatorApiException{code='ACCOUNT_NOT_FOUND', message='" + getMessage() + "'}";
    }
}