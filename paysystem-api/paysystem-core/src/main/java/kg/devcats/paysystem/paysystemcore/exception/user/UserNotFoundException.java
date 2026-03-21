package kg.devcats.paysystem.paysystemcore.exception.user;

import kg.devcats.paysystem.paysystemcore.exception.CoreException;
import kg.devcats.paysystem.paysystemcore.exception.ErrorCode;

public class UserNotFoundException extends CoreException {

    public UserNotFoundException(String message) {
        super(ErrorCode.USER_NOT_FOUND, message);
    }

    @Override
    public String toString() {
        return "UserNotFoundException{code='USER_NOT_FOUND', message='" + getMessage() + "'}";
    }

}
