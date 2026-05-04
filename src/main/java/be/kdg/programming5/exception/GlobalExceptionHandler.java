package be.kdg.programming5.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DataAccessException.class)
    public String handleDatabaseException(DataAccessException ex, Model model) {
        logger.error("Database error: ", ex);
        model.addAttribute("errorMessage", "A database error occurred: " + ex.getMessage());
        return "error-database";
    }

    @ExceptionHandler(Exception.class)
    public String handleOtherExceptions(Exception ex, Model model) {
        logger.error("Unexpected error: ", ex);
        model.addAttribute("errorMessage", "An unexpected error occurred: " + ex.getMessage());
        return "error-general";
    }
    @ExceptionHandler(CountryNotFoundException.class)
    public String handleCountryNotFound(CountryNotFoundException ex, Model model) {
        logger.error("Country not found: ", ex);
        model.addAttribute("errorMessage", ex.getMessage());
        return "error-general";
    }

    @ExceptionHandler(OlympicSportNotFoundException.class)
    public String handleSportEventNotFound(OlympicSportNotFoundException ex, Model model) {
        logger.error("Sport event not found: ", ex);
        model.addAttribute("errorMessage", ex.getMessage());
        return "error-general";
    }
}
