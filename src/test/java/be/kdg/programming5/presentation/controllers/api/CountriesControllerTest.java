package be.kdg.programming5.presentation.controllers.api;

import be.kdg.programming5.domain.Continent;
import be.kdg.programming5.domain.Country;
import be.kdg.programming5.repository.CountryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class CountriesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private be.kdg.programming5.repository.CountryRepository countryRepository;

    @Autowired
    private be.kdg.programming5.repository.AthleteRepository athleteRepository;

    @Autowired
    private be.kdg.programming5.repository.UserRepository userRepository;

    @Autowired
    private be.kdg.programming5.repository.MedalistRepository medalistRepository;

    @Autowired
    private be.kdg.programming5.repository.OlympicSportRepository olympicSportRepository;

    private int jamaicaId;

    @BeforeEach
    void setUp() {
        medalistRepository.deleteAll();
        athleteRepository.deleteAll();
        olympicSportRepository.deleteAll();
        countryRepository.deleteAll();
        userRepository.deleteAll();

        Country jamaica = new Country("Jamaica", 3, "jamaica.png", Continent.NORTH_AMERICA, new ArrayList<>());
        jamaica = countryRepository.save(jamaica);
        jamaicaId = jamaica.getId();

        Country belgium = new Country("Belgium", 11, "belgium.png", Continent.EUROPE, new ArrayList<>());
        countryRepository.save(belgium);
    }

    @Test
    void getCountriesShouldReturnAllCountries() throws Exception {
        mockMvc.perform(get("/api/countries")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Jamaica"))
                .andExpect(jsonPath("$[1].name").value("Belgium"));
    }

    @Test
    void getCountryShouldReturnSpecificCountry() throws Exception {
        mockMvc.perform(get("/api/countries/" + jamaicaId)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Jamaica"))
                .andExpect(jsonPath("$.continent").value("NORTH_AMERICA"));
    }

    @Test
    void getCountryShouldReturnNotFoundForInvalidId() throws Exception {
        mockMvc.perform(get("/api/countries/9999")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteCountryShouldRemoveCountry() throws Exception {
        mockMvc.perform(delete("/api/countries/" + jamaicaId).with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/countries/" + jamaicaId))
                .andExpect(status().isNotFound());
    }
}
