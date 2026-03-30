package be.kdg.programming5.presentation.controllers.api;

import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Country;
import be.kdg.programming5.presentation.controllers.api.dto.AthleteDto;
import be.kdg.programming5.presentation.mappers.AthleteMapper;
import be.kdg.programming5.service.AthleteService;
import be.kdg.programming5.service.CountryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/athletes")
public class AthletesController {

    private final AthleteService athleteService;
    private final CountryService countryService;
    private final AthleteMapper athleteMapper;

    public AthletesController(AthleteService athleteService, CountryService countryService, AthleteMapper athleteMapper) {
        this.athleteService = athleteService;
        this.countryService = countryService;
        this.athleteMapper = athleteMapper;
    }

    @GetMapping("/{id}")
    public ResponseEntity<AthleteDto> getAthlete(@PathVariable int id) {
        Athlete athlete = athleteService.getAthleteById(id);

        if (athlete == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(athleteMapper.toDto(athlete));
    }

    @PostMapping
    public ResponseEntity<AthleteDto> createAthlete(@Valid @RequestBody AthleteDto athleteDto) {
        Athlete athlete = athleteMapper.toEntity(athleteDto);
        if (athleteDto.countryName() != null) {
            Country country = countryService.getCountryByName(athleteDto.countryName());
            athlete.setCountry(country);
        }
        athleteService.save(athlete);
        return ResponseEntity.status(HttpStatus.CREATED).body(athleteMapper.toDto(athlete));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<AthleteDto> updateAthlete(@PathVariable int id, @RequestBody AthleteDto athleteDto) {
        Athlete athlete = athleteService.getAthleteById(id);
        if (athlete == null) {
            return ResponseEntity.notFound().build();
        }
        athleteMapper.updateEntityFromDto(athleteDto, athlete);
        if (athleteDto.countryName() != null) {
            Country country = countryService.getCountryByName(athleteDto.countryName());
            athlete.setCountry(country);
        }
        athleteService.save(athlete);
        return ResponseEntity.ok(athleteMapper.toDto(athlete));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAthlete(@PathVariable int id) {
        Athlete athlete = athleteService.getAthleteById(id);

        if (athlete == null) {
            return ResponseEntity.notFound().build();
        }

        athleteService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<AthleteDto>> getAllAthletes(
            @RequestParam(required = false) String country) {

        List<Athlete> athletes = athleteService.getAthletes();

        if (country != null && !country.isBlank()) {
            String lowerCountry = country.toLowerCase();

            athletes = athletes.stream()
                    .filter(a ->
                            a.getCountry() != null &&
                                    a.getCountry().getName() != null &&
                                    a.getCountry().getName().toLowerCase().startsWith(lowerCountry)
                    )
                    .toList();
        }

        List<AthleteDto> dtos = athletes.stream()
                .map(athleteMapper::toDto)
                .toList();

        return ResponseEntity.ok(dtos);
    }
}