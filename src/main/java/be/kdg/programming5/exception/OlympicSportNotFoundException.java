package be.kdg.programming5.exception;

public class OlympicSportNotFoundException extends RuntimeException {

    public OlympicSportNotFoundException(String message) {
        super(message);
    }

    public OlympicSportNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
