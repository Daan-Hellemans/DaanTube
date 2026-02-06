package be.kdg.programming5.exception;

public class CountryNotFoundException extends RuntimeException {

  public CountryNotFoundException(String message) {
    super(message);
  }

  public CountryNotFoundException(String message, Throwable cause) {
    super(message, cause);
  }
}
