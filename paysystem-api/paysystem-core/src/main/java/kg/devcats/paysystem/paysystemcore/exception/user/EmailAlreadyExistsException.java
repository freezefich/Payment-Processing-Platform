package kg.devcats.paysystem.paysystemcore.exception.user;

import kg.devcats.paysystem.paysystemcore.exception.CoreException;
import kg.devcats.paysystem.paysystemcore.exception.ErrorCode;

public class EmailAlreadyExistsException extends CoreException {

    public EmailAlreadyExistsException(String message) {
        super(ErrorCode.EMAIL_ALREADY_EXISTS, message);
    }

    @Override
    public String toString() {
        return "EmailAlreadyExistsException{code='EMAIL_ALREADY_EXISTS', message='" + getMessage() + "'}";
    }

}
