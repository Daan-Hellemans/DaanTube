package be.kdg.programming5.repository;

import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Country;
import be.kdg.programming5.domain.Medalist;
import be.kdg.programming5.domain.Medal;
import be.kdg.programming5.domain.OlympicSport;
import be.kdg.programming5.domain.Continent;
import be.kdg.programming5.domain.User;
import be.kdg.programming5.domain.UserRole;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceUnitUtil;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AthleteRepositoryTest {

    @Autowired
    private AthleteRepositorySpringData athleteRepository;

    @Autowired
    private CountryRepositorySpringData countryRepository;

    @Autowired
    private OlympicSportRepositorySpringData olympicSportRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MedalistRepository medalistRepository;

    @Autowired
    private EntityManager entityManager;

    private Athlete athlete;
    private Country country;
    private OlympicSport sport;
    private User user;

    @BeforeEach
    void setUp() {
        country = new Country("TestCountry", 10, "test.png", Continent.EUROPE, new ArrayList<>());
        country = countryRepository.save(country);

        user = new User("testuser", "password", UserRole.USER);
        user = userRepository.save(user);

        athlete = new Athlete("Test Athlete", true, LocalDate.of(1990, 1, 1), "athlete.png", 1.85, country);
        athlete.setUser(user);
        athlete = athleteRepository.save(athlete);

        sport = new OlympicSport("Test Sport", null, null);
        sport = olympicSportRepository.save(sport);

        Medalist medalist = new Medalist(athlete, sport, Medal.GOLD);
        medalistRepository.save(medalist);
        athlete.addMedal(medalist);
        
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void deleteAthleteWithMedalsShouldFail() {
        int athleteId = athlete.getId();
        assertNotNull(athleteRepository.findById(athleteId).orElse(null));
        assertThrows(Exception.class, () -> {
            athleteRepository.deleteById(athleteId);
            entityManager.flush();
        });
    }

    @Test
    void athleteNameShouldNotBeNull() {
        Athlete invalidAthlete = new Athlete(null, true, LocalDate.now(), "img.png", 1.70, country);
        assertThrows(Exception.class, () -> {
            athleteRepository.save(invalidAthlete);
            entityManager.flush();
        });
    }

    @Test
    void testEagerAndLazyLoading() {
        int athleteId = athlete.getId();
        entityManager.clear();
        Athlete loadedAthlete = athleteRepository.findById(athleteId).orElseThrow();
        PersistenceUnitUtil unitUtil = entityManager.getEntityManagerFactory().getPersistenceUnitUtil();

        assertFalse(unitUtil.isLoaded(loadedAthlete, "user"), "User should be lazily loaded");
        assertFalse(unitUtil.isLoaded(loadedAthlete, "country"), "Country should be lazily loaded");
    }
}
