package kg.devcats.paysystem.paysystemcore.exception.service;

import kg.devcats.paysystem.paysystemcore.exception.CoreException;
import kg.devcats.paysystem.paysystemcore.exception.ErrorCode;

public class ServiceNotFoundException extends CoreException {

    public ServiceNotFoundException(String message) {
        super(ErrorCode.SERVICE_NOT_FOUND,message);
    }

    @Override
    public String toString() {
        return "AggregatorApiException{code='SERVICE_NOT_FOUND', message='" + getMessage() + "'}";
    }
}
