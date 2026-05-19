package be.kdg.programming5.presentation.controllers.api;

import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.User;
import be.kdg.programming5.presentation.controllers.api.dto.AthleteDto;
import be.kdg.programming5.presentation.mappers.AthleteMapper;
import be.kdg.programming5.service.AthleteService;
import be.kdg.programming5.service.CountryService;
import be.kdg.programming5.service.springdata.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/athletes")
public class AthletesController {

    private final AthleteService athleteService;
    private final CountryService countryService;
    private final AthleteMapper athleteMapper;
    private final UserService userService;

    public AthletesController(AthleteService athleteService, CountryService countryService, AthleteMapper athleteMapper, UserService userService) {
        this.athleteService = athleteService;
        this.countryService = countryService;
        this.athleteMapper = athleteMapper;
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<AthleteDto> getAthlete(@PathVariable int id) {
        return athleteService.getAthleteById(id)
                .map(athlete -> ResponseEntity.ok(athleteMapper.toDto(athlete)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping(consumes = org.springframework.http.MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AthleteDto> createAthlete(@Valid @RequestBody AthleteDto athleteDto, Principal principal) {
        Athlete athlete = athleteMapper.toEntity(athleteDto);
        if (athleteDto.countryName() != null) {
            countryService.getCountryByName(athleteDto.countryName())
                    .ifPresent(athlete::setCountry);
        }

        if (principal != null) {
            User user = userService.getUserByName(principal.getName()).orElse(null);
            athlete.setUser(user);
        }

        athleteService.save(athlete);
        return ResponseEntity.status(HttpStatus.CREATED).body(athleteMapper.toDto(athlete));
    }

    @PostMapping(consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AthleteDto> createAthlete(
            @RequestParam String name,
            @RequestParam boolean active,
            @RequestParam String birthDate,
            @RequestParam double height,
            @RequestParam(required = false) String countryName,
            @RequestParam(required = false) MultipartFile pictureFile,
            Principal principal
    ) throws IOException {
        Athlete athlete = new Athlete();
        athlete.setName(name);
        athlete.setActive(active);
        athlete.setBirthDate(java.time.LocalDate.parse(birthDate));
        athlete.setHeight(height);

        if (countryName != null && !countryName.isBlank()) {
            countryService.getCountryByName(countryName)
                    .ifPresent(athlete::setCountry);
        }

        if (principal != null) {
            User user = userService.getUserByName(principal.getName()).orElse(null);
            athlete.setUser(user);
        }

        if (pictureFile != null && !pictureFile.isEmpty()) {
            Path uploadPath = Paths.get(System.getProperty("user.dir"), "src", "main", "resources", "static", "images");
            Files.createDirectories(uploadPath);

            String originalFilename = pictureFile.getOriginalFilename();
            if (originalFilename != null && !originalFilename.isBlank()) {
                String filename = Paths.get(originalFilename).getFileName().toString();
                Path filePath = uploadPath.resolve(filename);
                Files.copy(pictureFile.getInputStream(), filePath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                athlete.setPicture("/images/" + filename);
            } else {
                athlete.setPicture("/images/Unknown_person.jpg");
            }
        } else {
            athlete.setPicture("/images/Unknown_person.jpg");
        }

        athleteService.save(athlete);
        return ResponseEntity.status(HttpStatus.CREATED).body(athleteMapper.toDto(athlete));
    }

    @PatchMapping(value = "/{id}", consumes = org.springframework.http.MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AthleteDto> updateAthlete(@PathVariable int id, @RequestBody AthleteDto athleteDto, Principal principal) {
        return athleteService.getAthleteById(id).map(athlete -> {
            if (!hasPermissionToModify(athlete, principal)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).<AthleteDto>build();
            }

            athleteMapper.updateEntityFromDto(athleteDto, athlete);
            if (athleteDto.countryName() != null) {
                countryService.getCountryByName(athleteDto.countryName())
                        .ifPresent(athlete::setCountry);
            }
            athleteService.save(athlete);
            return ResponseEntity.ok(athleteMapper.toDto(athlete));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping(value = "/{id}", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AthleteDto> updateAthlete(
            @PathVariable int id,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) Double height,
            @RequestParam(required = false) String countryName,
            @RequestParam(required = false) MultipartFile pictureFile,
            Principal principal
    ) throws IOException {
        return athleteService.getAthleteById(id).map(athlete -> {
            if (!hasPermissionToModify(athlete, principal)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).<AthleteDto>build();
            }

            if (name != null) athlete.setName(name);
            if (active != null) athlete.setActive(active);
            if (height != null) athlete.setHeight(height);
            if (countryName != null) {
                countryService.getCountryByName(countryName)
                        .ifPresent(athlete::setCountry);
            }

            if (pictureFile != null && !pictureFile.isEmpty()) {
                try {
                    Path uploadPath = Paths.get(System.getProperty("user.dir"), "src", "main", "resources", "static", "images");
                    Files.createDirectories(uploadPath);

                    String originalFilename = pictureFile.getOriginalFilename();
                    if (originalFilename != null && !originalFilename.isBlank()) {
                        String filename = Paths.get(originalFilename).getFileName().toString();
                        Path filePath = uploadPath.resolve(filename);
                        Files.copy(pictureFile.getInputStream(), filePath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                        athlete.setPicture("/images/" + filename);
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

            athleteService.save(athlete);
            return ResponseEntity.ok(athleteMapper.toDto(athlete));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAthlete(@PathVariable int id, Principal principal) {
        return athleteService.getAthleteById(id).map(athlete -> {
            if (!hasPermissionToModify(athlete, principal)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).<Void>build();
            }

            athleteService.deleteById(id);
            return ResponseEntity.noContent().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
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

    private boolean hasPermissionToModify(Athlete athlete, Principal principal) {
        if (principal == null) return false;
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) return true;

        if (athlete.getUser() != null) {
            return athlete.getUser().getUsername().equals(principal.getName());
        }
        
        return false;
    }
}