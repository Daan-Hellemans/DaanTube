package be.kdg.programming5.presentation.controllers.api.dto;

import java.time.LocalDate;
import java.util.List;

public record AthleteDto(
        Integer id,
        String name,
        boolean active,
        LocalDate birthDate,
        String picture,
        double height,
        String countryName,
        List<MedalistDto> medals
) {

}