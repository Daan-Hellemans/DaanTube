package be.kdg.programming5.presentation.controllers.api.dto;

import be.kdg.programming5.domain.Continent;

import java.util.List;

public record CountryDto(
        Integer id,
        String name,
        int populationInMillion,
        String image,
        Continent continent,
        List<AthleteDto> athletes
) {
}