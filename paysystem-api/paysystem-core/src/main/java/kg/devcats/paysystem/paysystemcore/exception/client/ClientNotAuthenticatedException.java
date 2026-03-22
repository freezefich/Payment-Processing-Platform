package kg.devcats.paysystem.paysystemcore.exception.client;

import kg.devcats.paysystem.paysystemcore.exception.CoreException;
import kg.devcats.paysystem.paysystemcore.exception.ErrorCode;

public class ClientNotAuthenticatedException extends CoreException {

    public ClientNotAuthenticatedException(String message) {
        super(ErrorCode.CLIENT_NOT_AUTHENTICATED, message);
    }

    @Override
    public String toString() {
        return "CoreException{code='CLIENT_NOT_AUTHENTICATED', message='" + getMessage() + "'}";
    }

}
