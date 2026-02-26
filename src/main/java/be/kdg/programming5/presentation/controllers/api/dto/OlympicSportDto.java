package be.kdg.programming5.presentation.controllers.api.dto;

import be.kdg.programming5.domain.Category;

import java.time.LocalDate;
import java.util.List;

public record OlympicSportDto(
        Integer id,
        String name,
        LocalDate eventDate,
        Category category,
        List<MedalistDto> medalists
) {

}