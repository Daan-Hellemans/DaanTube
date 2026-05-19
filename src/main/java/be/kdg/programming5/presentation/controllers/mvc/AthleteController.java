package be.kdg.programming5.presentation.controllers.mvc;

import be.kdg.programming5.domain.OlympicSport;
import be.kdg.programming5.domain.User;
import be.kdg.programming5.service.MedalistService;
import be.kdg.programming5.service.springdata.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Country;
import be.kdg.programming5.exception.AthleteNotFoundException;
import be.kdg.programming5.presentation.controllers.mvc.viewmodels.AthleteFormViewModel;
import be.kdg.programming5.service.AthleteService;
import be.kdg.programming5.service.CountryService;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.util.List;
import java.util.logging.Logger;

@Controller
@RequestMapping("/athletes")
public class AthleteController {
    private final Logger logger = Logger.getLogger(this.getClass().getName());
    private final AthleteService athleteService;
    private final CountryService countryService;
    private final UserService userService;

    public AthleteController(AthleteService athleteService, CountryService countryService, UserService userService) {
        this.athleteService = athleteService;
        this.countryService = countryService;
        this.userService = userService;
    }

    @GetMapping
    public String showAthletes(
            @RequestParam(required = false) String active,
            @RequestParam(required = false) String country,
            Model model) {

        logger.info("GET /athletes called with active filter: " + active);

        List<Athlete> athletes = athleteService.getAthletes();
        logger.info("Total athletes before filtering: " + athletes.size());

        if (active != null && !active.isEmpty()) {
            boolean isActive = Boolean.parseBoolean(active);
            athletes = athletes.stream()
                    .filter(a -> a.isActive() == isActive)
                    .toList();
            logger.info("Total athletes after filtering by active='" + active + "': " + athletes.size());

        }
        if (country != null && !country.isEmpty()) {
            String lowerCountry = country.toLowerCase();
            athletes = athletes.stream()
                    .filter(a -> a.getCountry() != null && a.getCountry().getName().toLowerCase().startsWith(lowerCountry))
                    .toList();
            logger.info("Total athletes after filtering by country='" + active + "': " + athletes.size());


        }


        model.addAttribute("athletes", athletes);
        model.addAttribute("activeFilter", active);
        model.addAttribute("countries", countryService.getCountries().stream()
                .sorted(java.util.Comparator.comparing(Country::getName))
                .toList());

        return "athletes";
    }

    @GetMapping("/add")
    public String showAddAthleteForm(Model model) {
        model.addAttribute("athleteForm", new AthleteFormViewModel());
        model.addAttribute("countries", countryService.getCountries().stream()
                .sorted(java.util.Comparator.comparing(Country::getName))
                .toList());
        return "addathlete";
    }

    @PostMapping("/add")
    public String addAthlete(
            @ModelAttribute("athleteForm") @Valid AthleteFormViewModel form,
            BindingResult result,
            Model model,
            Principal principal) throws Exception {

        if (result.hasErrors()) {
            model.addAttribute("countries", countryService.getCountries().stream()
                    .sorted(java.util.Comparator.comparing(Country::getName))
                    .toList());
            return "addathlete";
        }

        Athlete athlete = new Athlete();
        athlete.setName(form.getName());
        athlete.setActive(form.isActive());
        athlete.setBirthDate(form.getBirthDate());
        athlete.setHeight(form.getHeight());

        Country country = countryService.getCountryById(form.getCountryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Country not found"));
        athlete.setCountry(country);
        country.addAthlete(athlete);

        if (principal != null) {
            User user = userService.getUserByName(principal.getName()).orElse(null);
            athlete.setUser(user);
        }

        if (form.getPicture() != null && !form.getPicture().isEmpty()) {

            Path uploadPath = Paths.get(
                    System.getProperty("user.dir"),
                    "src", "main", "resources", "static", "images"
            );

            Files.createDirectories(uploadPath);

            String originalFilename = form.getPicture().getOriginalFilename();

            if (originalFilename == null || originalFilename.isBlank()) {
                athlete.setPicture("/images/Unknown_person.jpg");
            } else {
                String filename = Paths.get(originalFilename).getFileName().toString();

                Path filePath = uploadPath.resolve(filename);

                Files.copy(
                        form.getPicture().getInputStream(),
                        filePath,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING
                );

                athlete.setPicture("/images/" + filename);
            }
        } else {
            athlete.setPicture("/images/Unknown_person.jpg");
        }


        athleteService.save(athlete);
        return "redirect:/athletes";
    }

    @GetMapping("/{id}")
    public String showAthleteDetails(@PathVariable int id, Model model) {
        Athlete athlete = athleteService.getAthleteById(id)
                .orElseThrow(() -> new AthleteNotFoundException("Athlete with ID " + id + " not found"));

        List<OlympicSport> sports = athleteService.getSportsByAthlete(athlete);

        model.addAttribute("athlete", athlete);
        model.addAttribute("sports", sports);
        return "athlete";
    }
    @GetMapping("/active")
    public String showActiveAthletes(Model model) {
        List<Athlete> activeAthletes = athleteService.findActiveAthletes();
        model.addAttribute("athletes", activeAthletes);
        model.addAttribute("filterTitle", "Active Athletes");
        return "athletes-filtered";
    }

    @GetMapping("/height")
    public String showAthletesByHeight(@RequestParam double min, @RequestParam double max, Model model) {
        List<Athlete> athletesByHeight = athleteService.findByHeightRange(min, max);
        model.addAttribute("athletes", athletesByHeight);
        model.addAttribute("filterTitle", "Athletes between " + min + "m and " + max + "m");
        return "athletes-filtered";
    }
    
    @PostMapping("/{id}/delete")
    public String deleteAthlete(@PathVariable int id, Model model, Principal principal) {
        Athlete athlete = athleteService.getAthleteById(id)
                .orElseThrow(() -> new AthleteNotFoundException("Athlete with ID " + id + " not found"));

        if (!hasPermissionToModify(athlete, principal)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to delete this athlete.");
        }

        try {
            athleteService.deleteById(id);
            logger.info("Deleted athlete with ID " + id);
            return "redirect:/athletes";
        } catch (AthleteNotFoundException ex) {
            logger.warning("Failed to delete athlete with ID " + id + ": " + ex.getMessage());
            model.addAttribute("errorMessage", ex.getMessage());
            return "error-custom";
        }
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
