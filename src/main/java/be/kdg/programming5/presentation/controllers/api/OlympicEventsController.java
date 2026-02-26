package be.kdg.programming5.presentation.controllers.api;

import be.kdg.programming5.domain.OlympicSport;
import be.kdg.programming5.presentation.controllers.api.dto.MedalistDto;
import be.kdg.programming5.presentation.controllers.api.dto.OlympicSportDto;
import be.kdg.programming5.service.OlympicSportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/olympicevents")
public class OlympicEventsController {

    private final OlympicSportService sportService;

    public OlympicEventsController(OlympicSportService sportService) {
        this.sportService = sportService;
    }

    @GetMapping
    public ResponseEntity<List<OlympicSportDto>> getOlympicSports() {
        List<OlympicSportDto> dtos = sportService.getSports().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OlympicSportDto> getOlympicSportById(@PathVariable int id) {
        OlympicSport sport = sportService.getOlympicSportByIdWithMedalists(id);
        if (sport == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(mapToDto(sport));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOlympicSportById(@PathVariable int id) {
        OlympicSport sport = sportService.getOlympicSportByIdWithMedalists(id);
        if (sport == null) {
            return ResponseEntity.notFound().build();
        }
        sportService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private OlympicSportDto mapToDto(OlympicSport sport) {
        return new OlympicSportDto(
                sport.getId(),
                sport.getName(),
                sport.getEventDate(),
                sport.getCategory(),
                sport.getMedalists() != null
                        ? sport.getMedalists().stream()
                        .map(m -> new MedalistDto(
                                m.getSport() != null ? m.getSport().getName() : null,
                                m.getMedal() != null ? m.getMedal().name() : null,
                                m.getScore()
                        ))
                        .collect(Collectors.toList())
                        : List.of()
        );
    }
}