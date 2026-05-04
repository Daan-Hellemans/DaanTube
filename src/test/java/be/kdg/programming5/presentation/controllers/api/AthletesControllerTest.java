package be.kdg.programming5.presentation.controllers.api;

import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Country;
import be.kdg.programming5.domain.Continent;
import be.kdg.programming5.repository.AthleteRepository;
import be.kdg.programming5.repository.CountryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AthletesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AthleteRepository athleteRepository;

    @Autowired
    private CountryRepository countryRepository;

    private int athleteId;

    @BeforeEach
    void setUp() {
        athleteRepository.deleteAll();
        countryRepository.deleteAll();

        Country jamaica = new Country("Jamaica", 3, "jamaica.png", Continent.NORTH_AMERICA, new ArrayList<>());
        jamaica = countryRepository.save(jamaica);

        Athlete bolt = new Athlete("Usain Bolt", false, LocalDate.of(1986, 8, 21), "bolt.png", 1.95, jamaica);
        bolt = athleteRepository.save(bolt);
        athleteId = bolt.getId();

        Athlete fraser = new Athlete("Shelly-Ann Fraser-Pryce", true, LocalDate.of(1986, 12, 27), "fraser.png", 1.52, jamaica);
        athleteRepository.save(fraser);
    }

    @Test
    void getAthletesShouldReturnAllAthletes() throws Exception {
        mockMvc.perform(get("/api/athletes")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("Usain Bolt")))
                .andExpect(jsonPath("$[1].name", is("Shelly-Ann Fraser-Pryce")));
    }

    @Test
    void getAthleteByIdShouldReturnAthleteWhenExists() throws Exception {
        mockMvc.perform(get("/api/athletes/" + athleteId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Usain Bolt")))
                .andExpect(jsonPath("$.countryName", is("Jamaica")));
    }

    @Test
    void getAthleteByIdShouldReturnNotFoundWhenDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/athletes/9999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
