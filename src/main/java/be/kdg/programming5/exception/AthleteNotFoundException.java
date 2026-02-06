package be.kdg.programming5.exception;

public class AthleteNotFoundException extends RuntimeException {
    public AthleteNotFoundException(String message) {
        super(message);
    }

    public AthleteNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
