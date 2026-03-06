package be.kdg.programming5.presentation.controllers.api.dto;

import be.kdg.programming5.domain.Continent;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record CreateCountryDto(
        @NotEmpty
        String name,
        @Positive
        int populationInMillion,
        String image,
        @NotEmpty
        Continent continent
) {

}
