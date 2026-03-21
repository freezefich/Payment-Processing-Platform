package kg.devcats.paysystem.paysystemcore.exception.client;

import kg.devcats.paysystem.paysystemcore.exception.ErrorCode;
import kg.devcats.paysystem.paysystemcore.exception.CoreException;

public class ClientNotFoundException extends CoreException {

    public ClientNotFoundException(String message) {
        super(ErrorCode.CLIENT_NOT_FOUND, message);
    }

    @Override
    public String toString() {
        return "AggregatorApiException{code='CLIENT_NOT_FOUND', message='" + getMessage() + "'}";
    }
}
