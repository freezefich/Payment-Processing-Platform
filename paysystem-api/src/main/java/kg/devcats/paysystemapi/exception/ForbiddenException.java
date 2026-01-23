package kg.devcats.paysystemapi.exception;

public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }

    public ForbiddenException() {
        super("Access denied. You don't have permission to access this resource");
    }
}
