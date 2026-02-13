package be.kdg.programming5.presentation.controllers.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import be.kdg.programming5.domain.Continent;
import be.kdg.programming5.domain.Country;
import be.kdg.programming5.exception.CountryNotFoundException;
import be.kdg.programming5.service.CountryService;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/countries")
public class CountryController {

    private final CountryService countryService;
    public CountryController(CountryService countryRepository) {
        this.countryService = countryRepository;
    }
    @GetMapping
    public String showCountries(@RequestParam(required = false) String continent,
                                Model model) {
        List<Country> countries = countryService.getCountries();

        if (continent != null && !continent.isEmpty()) {
            countries = countries.stream()
                    .filter(c -> c.getContinent() != null && c.getContinent().name().equalsIgnoreCase(continent))
                    .collect(Collectors.toList());
        }
        model.addAttribute("countries", countries);
        model.addAttribute("continentFilter", continent);
        List<Continent> continents = Arrays.asList(Continent.values());
        model.addAttribute("continents", continents);
        return "countries";
    }
    @GetMapping("/{id}")
    public String showCountryDetails(@PathVariable int id, Model model) {
        Country country = countryService.getCountryById(id);
        if (country == null) {
            throw new CountryNotFoundException("Country with ID " + id + " not found");
        }
        model.addAttribute("country", country);
        return "country";
    }
    @PostMapping("/delete/{id}")
    public String deleteCountry(@PathVariable int id) {
        countryService.deleteById(id);
        return "redirect:/countries";
    }

}
