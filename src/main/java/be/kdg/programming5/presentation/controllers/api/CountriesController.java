package be.kdg.programming5.presentation.controllers.api;

import be.kdg.programming5.presentation.controllers.api.dto.AthleteDto;
import be.kdg.programming5.presentation.controllers.api.dto.CountryDto;
import be.kdg.programming5.presentation.controllers.api.dto.MedalistDto;
import be.kdg.programming5.service.CountryService;
import be.kdg.programming5.domain.Country;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/countries")
public class CountriesController {
    private final CountryService countryService;

    public CountriesController(CountryService countryService) {
        this.countryService = countryService;
    }
    @GetMapping
    public ResponseEntity<List<CountryDto>> getCountries() {
        List<CountryDto> dtos = countryService.getCountries().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
    @GetMapping("/{id}")
    public ResponseEntity<CountryDto> getCountry(@PathVariable int id) {
        Country country = countryService.getCountryById(id);
        if (country == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(mapToDto(country));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCountry(@PathVariable int id) {
        Country country = countryService.getCountryById(id);
        if (country == null) {
            return ResponseEntity.notFound().build();
        }
        countryService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    private CountryDto mapToDto(Country country) {
        return new CountryDto(
                country.getId(),
                country.getName(),
                country.getPopulationInMillion(),
                country.getImage(),
                country.getContinent(),
                country.getAthletes() != null
                        ? country.getAthletes().stream()
                        .map(a -> new AthleteDto(
                                a.getId(),
                                a.getName(),
                                a.isActive(),
                                a.getBirthDate(),
                                a.getPicture(),
                                a.getHeight(),
                                a.getCountry() != null ? a.getCountry().getName() : null,
                                a.getMedals() != null
                                        ? a.getMedals().stream()
                                        .map(m -> new MedalistDto(
                                                m.getSport() != null ? m.getSport().getName() : null,
                                                m.getMedal() != null ? m.getMedal().name() : null,
                                                m.getScore()
                                        ))
                                        .toList()
                                        : List.of()
                        ))
                        .toList()
                        : List.of()
        );
    }
}