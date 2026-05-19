package be.kdg.programming5.presentation.controllers.api;

import be.kdg.programming5.domain.Continent;
import be.kdg.programming5.presentation.controllers.api.dto.AthleteDto;
import be.kdg.programming5.presentation.controllers.api.dto.CountryDto;
import be.kdg.programming5.presentation.controllers.api.dto.MedalistDto;
import be.kdg.programming5.service.CountryService;
import be.kdg.programming5.domain.Country;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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
        return countryService.getCountryById(id)
                .map(country -> ResponseEntity.ok(mapToDto(country)))
                .orElse(ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCountry(@PathVariable int id) {
        return countryService.getCountryById(id).map(country -> {
            countryService.deleteById(id);
            return ResponseEntity.noContent().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping
    public ResponseEntity<CountryDto> addCountry(
            @RequestParam String name,
            @RequestParam int populationInMillion,
            @RequestParam Continent continent,
            @RequestParam(required = false) MultipartFile imageFile
    ) throws IOException {
        Country country = new Country();
        country.setName(name);
        country.setPopulationInMillion(populationInMillion);
        country.setContinent(continent);

        if (imageFile != null && !imageFile.isEmpty()) {
            Path uploadPath = Paths.get(System.getProperty("user.dir"), "src", "main", "resources", "static", "images");
            Files.createDirectories(uploadPath);

            String originalFilename = imageFile.getOriginalFilename();
            if (originalFilename != null && !originalFilename.isBlank()) {
                String filename = Paths.get(originalFilename).getFileName().toString();
                Path filePath = uploadPath.resolve(filename);
                Files.copy(imageFile.getInputStream(), filePath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                country.setImage("/images/" + filename);
            } else {
                country.setImage("/images/Unknown_country.png");
            }
        } else {
            country.setImage("/images/Unknown_country.png");
        }

        Country saved = countryService.save(country);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToDto(saved));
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
                                a.getMedalists() != null
                                        ? a.getMedalists().stream()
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