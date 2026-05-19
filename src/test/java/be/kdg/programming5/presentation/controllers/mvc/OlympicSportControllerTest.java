package be.kdg.programming5.presentation.controllers.mvc;

import be.kdg.programming5.domain.Category;
import be.kdg.programming5.domain.Continent;
import be.kdg.programming5.domain.Country;
import be.kdg.programming5.domain.OlympicSport;
import be.kdg.programming5.repository.AthleteRepository;
import be.kdg.programming5.repository.CountryRepository;
import be.kdg.programming5.repository.OlympicSportRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class OlympicSportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OlympicSportRepository olympicSportRepository;

    @Autowired
    private AthleteRepository athleteRepository;

    @Autowired
    private be.kdg.programming5.repository.CountryRepository countryRepository;

    @Autowired
    private be.kdg.programming5.repository.MedalistRepository medalistRepository;

    @Autowired
    private be.kdg.programming5.repository.UserRepository userRepository;

    private int sportId;

    @BeforeEach
    void setUp() {
        medalistRepository.deleteAll();
        athleteRepository.deleteAll();
        olympicSportRepository.deleteAll();
        countryRepository.deleteAll();
        userRepository.deleteAll();

        OlympicSport sport = new OlympicSport();
        sport.setName("100m Sprint");
        sport.setCategory(Category.TRACK);
        sport.setEventDate(LocalDate.now().plusDays(10));
        sport = olympicSportRepository.save(sport);
        sportId = sport.getId();

        OlympicSport otherSport = new OlympicSport();
        otherSport.setName("Swimming 200m");
        otherSport.setCategory(Category.AQUATIC);
        otherSport.setEventDate(LocalDate.now().plusDays(11));
        olympicSportRepository.save(otherSport);
    }

    @Test
    void showSportsShouldRenderViewWithSports() throws Exception {
        mockMvc.perform(get("/olympicsports"))
                .andExpect(status().isOk())
                .andExpect(view().name("olympicsports"))
                .andExpect(model().attributeExists("sports"))
                .andExpect(content().string(containsString("100m Sprint")))
                .andExpect(content().string(containsString("Swimming 200m")));
    }

    @Test
    void showSportsWithFilterShouldReturnFilteredSports() throws Exception {
        mockMvc.perform(get("/olympicsports").param("category", "TRACK"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("100m Sprint")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Swimming 200m"))));
    }

    @Test
    void showSearchPageShouldRenderDedicatedView() throws Exception {
        mockMvc.perform(get("/olympicsports/search"))
                .andExpect(status().isOk())
                .andExpect(view().name("search-sports"))
                .andExpect(model().attributeDoesNotExist("searchTerm"))
                .andExpect(content().string(containsString("Ready to search?")));
    }

    @Test
    void showSearchPageWithQueryShouldReturnMatchingSports() throws Exception {
        mockMvc.perform(get("/olympicsports/search").param("search", "Sprint"))
                .andExpect(status().isOk())
                .andExpect(view().name("search-sports"))
                .andExpect(model().attributeExists("sports"))
                .andExpect(model().attribute("searchTerm", "Sprint"))
                .andExpect(content().string(containsString("100m Sprint")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("Swimming 200m"))));
    }

    @Test
    void showSportDetailsShouldRenderViewWithDetails() throws Exception {
        mockMvc.perform(get("/olympicsports/" + sportId))
                .andExpect(status().isOk())
                .andExpect(view().name("olympicsport"))
                .andExpect(model().attributeExists("sport"))
                .andExpect(content().string(containsString("100m Sprint")));
    }

    @Test
    void showSportDetailsShouldReturnNotFoundForInvalidId() throws Exception {
        mockMvc.perform(get("/olympicsports/9999"))
                .andExpect(status().isNotFound());
    }
}
