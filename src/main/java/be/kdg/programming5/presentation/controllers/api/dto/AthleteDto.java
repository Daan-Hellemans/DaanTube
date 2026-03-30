package be.kdg.programming5.presentation.controllers.api.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public record AthleteDto(
        Integer id,
        @NotBlank(message = "Name is required")
        String name,
        boolean active,
        @Past(message = "Birth date must be in the past")
        LocalDate birthDate,
        String picture,
        @Positive(message = "Height must be positive")
        double height,
        String countryName,
        List<MedalistDto> medals
) {

}