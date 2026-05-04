package be.kdg.programming5.repository;

import be.kdg.programming5.domain.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceUnitUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CountryRepositoryTest {

    @Autowired
    private CountryRepositorySpringData countryRepository;

    @Autowired
    private AthleteRepositorySpringData athleteRepository;

    @Autowired
    private MedalistRepository medalistRepository;

    @Autowired
    private OlympicSportRepositorySpringData sportRepository;

    @Autowired
    private EntityManager entityManager;

    private Country country;

    @BeforeEach
    void setUp() {
        country = new Country("Testland", 5, "flag.png", Continent.EUROPE, new ArrayList<>());
        country = countryRepository.save(country);

        Athlete athlete = new Athlete("Country Test Athlete", true, LocalDate.now(), "img.png", 1.75, country);
        athlete = athleteRepository.save(athlete);

        OlympicSport sport = new OlympicSport("Country Test Sport", null, null);
        sport = sportRepository.save(sport);

        Medalist medalist = new Medalist(athlete, sport, Medal.GOLD);
        medalistRepository.save(medalist);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void findAllWithAthletesAndMedalsShouldLoadEverything() {
        List<Country> countries = countryRepository.findAllWithAthletesAndMedals();
        assertFalse(countries.isEmpty());
        Country loadedCountry = countries.stream()
                .filter(c -> c.getName().equals("Testland"))
                .findFirst()
                .orElseThrow();
        PersistenceUnitUtil unitUtil = entityManager.getEntityManagerFactory().getPersistenceUnitUtil();
        assertTrue(unitUtil.isLoaded(loadedCountry, "athletes"), "Athletes should be loaded");
        Athlete loadedAthlete = loadedCountry.getAthletes().get(0);
        assertTrue(unitUtil.isLoaded(loadedAthlete, "medalists"), "Medalists should be loaded");
        assertFalse(loadedAthlete.getMedalists().isEmpty());
        assertEquals("Country Test Sport", loadedAthlete.getMedalists().iterator().next().getSport().getName());
    }

    @Test
    void findByIdWithAthletesAndMedalsShouldLoadEverything() {
        Country loadedCountry = countryRepository.findByIdWithAthletesAndMedals(country.getId()).orElseThrow();
        entityManager.detach(loadedCountry);
        assertNotNull(loadedCountry.getAthletes());
        assertEquals(1, loadedCountry.getAthletes().size());
        assertEquals("Country Test Athlete", loadedCountry.getAthletes().get(0).getName());
        assertFalse(loadedCountry.getAthletes().get(0).getMedalists().isEmpty());
    }
}
