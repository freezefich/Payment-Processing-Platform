package kg.devcats.paysystem.paysystemcore.exception;

import lombok.Getter;

@Getter
public abstract class CoreException extends RuntimeException {

    private ErrorCode errorCode;

    protected CoreException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}