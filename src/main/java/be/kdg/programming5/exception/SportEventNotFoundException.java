package be.kdg.programming5.exception;

public class SportEventNotFoundException extends RuntimeException {

    public SportEventNotFoundException(String message) {
        super(message);
    }

    public SportEventNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
