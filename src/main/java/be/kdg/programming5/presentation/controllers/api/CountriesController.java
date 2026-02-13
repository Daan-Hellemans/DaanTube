package be.kdg.programming5.presentation.controllers.api;

import be.kdg.programming5.service.CountryService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/countries")
public class CountriesController {
    private final CountryService countryService;
    public CountriesController(CountryService countryService) {
        this.countryService = countryService;
    }
}
