package kg.devcats.paysystem.paysystemcore.exception.user;

import kg.devcats.paysystem.paysystemcore.exception.CoreException;
import kg.devcats.paysystem.paysystemcore.exception.ErrorCode;

public class InvalidPasswordException extends CoreException {

    public InvalidPasswordException(String message) {
        super(ErrorCode.INVALID_PASSWORD, message);
    }

    @Override
    public String toString() {
        return "AggregatorApiException{code='INVALID_PASSWORD', message='" + getMessage() + "'}";
    }

}

