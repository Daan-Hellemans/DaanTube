package be.kdg.programming5.presentation.controllers.api;

import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Medalist;
import be.kdg.programming5.presentation.controllers.api.dto.AthleteDto;
import be.kdg.programming5.presentation.controllers.api.dto.MedalistDto;
import be.kdg.programming5.service.AthleteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/athletes")
public class AthletesController {

    private final AthleteService athleteService;

    public AthletesController(AthleteService athleteService) {
        this.athleteService = athleteService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<AthleteDto> getAthlete(@PathVariable int id) {
        Athlete athlete = athleteService.getAthleteById(id);

        if (athlete == null) {
            return ResponseEntity.notFound().build();
        }

        AthleteDto dto = mapToDto(athlete);
        return ResponseEntity.ok(dto);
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
                .map(this::mapToDto)
                .toList();

        return ResponseEntity.ok(dtos);
    }
    private AthleteDto mapToDto(Athlete athlete) {
        List<MedalistDto> medalDtos = athlete.getMedals() != null
                ? athlete.getMedals().stream()
                .map(m -> new MedalistDto(
                        m.getSport() != null ? m.getSport().getName() : null,
                        m.getMedal() != null ? m.getMedal().toString() : null,
                        m.getScore()
                ))
                .toList()
                : List.of();

        return new AthleteDto(
                athlete.getId(),
                athlete.getName(),
                athlete.isActive(),
                athlete.getBirthDate(),
                athlete.getPicture(),
                athlete.getHeight(),
                athlete.getCountry() != null ? athlete.getCountry().getName() : null,
                medalDtos
        );
    }
}