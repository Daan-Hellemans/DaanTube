package be.kdg.programming5.presentation.controllers.mvc;

import be.kdg.programming5.domain.*;
import be.kdg.programming5.repository.AthleteRepository;
import be.kdg.programming5.repository.CountryRepository;
import be.kdg.programming5.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AthleteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AthleteRepository athleteRepository;

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private UserRepository userRepository;

    private int boltId;
    private int fraserId;
    private User owner;
    private User otherUser;

    @BeforeEach
    void setUp() {
        athleteRepository.deleteAll();
        countryRepository.deleteAll();
        userRepository.deleteAll();

        owner = new User("owner", "password", UserRole.USER);
        owner = userRepository.save(owner);

        otherUser = new User("other", "password", UserRole.USER);
        otherUser = userRepository.save(otherUser);

        User adminUser = new User("admin", "password", UserRole.ADMIN);
        userRepository.save(adminUser);

        Country jamaica = new Country("Jamaica", 3, "jamaica.png", Continent.NORTH_AMERICA, new ArrayList<>());
        jamaica = countryRepository.save(jamaica);

        Athlete bolt = new Athlete("Usain Bolt", false, LocalDate.of(1986, 8, 21), "bolt.png", 1.95, jamaica);
        bolt.setUser(owner);
        bolt = athleteRepository.save(bolt);
        boltId = bolt.getId();

        Athlete fraser = new Athlete("Shelly-Ann Fraser-Pryce", true, LocalDate.of(1986, 12, 27), "fraser.png", 1.52, jamaica);
        fraser = athleteRepository.save(fraser);
        fraserId = fraser.getId();
    }

    @Test
    void showAthletesShouldRenderViewWithAthletes() throws Exception {
        mockMvc.perform(get("/athletes"))
                .andExpect(status().isOk())
                .andExpect(view().name("athletes"))
                .andExpect(model().attributeExists("athletes"))
                .andExpect(content().string(containsString("Usain Bolt")))
                .andExpect(content().string(containsString("Shelly-Ann Fraser-Pryce")));
    }

    @Test
    void showAthleteDetailsShouldRenderViewWithDetails() throws Exception {
        mockMvc.perform(get("/athletes/" + boltId))
                .andExpect(status().isOk())
                .andExpect(view().name("athlete"))
                .andExpect(model().attributeExists("athlete"))
                .andExpect(content().string(containsString("Usain Bolt")))
                .andExpect(content().string(containsString("1.95m")));
    }

    @Test
    @WithUserDetails(value = "owner")
    void ownerShouldBeAbleToDeleteAthlete() throws Exception {
        mockMvc.perform(post("/athletes/" + boltId + "/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/athletes"));

        mockMvc.perform(get("/athletes/" + boltId))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithUserDetails(value = "admin")
    void adminShouldBeAbleToDeleteAnyAthlete() throws Exception {
        mockMvc.perform(post("/athletes/" + fraserId + "/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/athletes"));

        mockMvc.perform(get("/athletes/" + fraserId))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithUserDetails(value = "other")
    void nonOwnerShouldNotBeAbleToDeleteAthlete() throws Exception {
        mockMvc.perform(post("/athletes/" + boltId + "/delete").with(csrf()))
                .andExpect(status().isForbidden());
        
        mockMvc.perform(get("/athletes/" + boltId))
                .andExpect(status().isOk());
    }

    @Test
    void anonymousUserShouldNotBeAbleToDeleteAthlete() throws Exception {
        mockMvc.perform(post("/athletes/" + boltId + "/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }
}
