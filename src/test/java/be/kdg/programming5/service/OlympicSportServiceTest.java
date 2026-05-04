package be.kdg.programming5.service;

import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Medal;
import be.kdg.programming5.domain.Medalist;
import be.kdg.programming5.domain.OlympicSport;
import be.kdg.programming5.repository.AthleteRepositorySpringData;
import be.kdg.programming5.repository.OlympicSportRepositorySpringData;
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
class OlympicSportServiceTest {

    @Autowired
    private OlympicSportService olympicSportService;

    @Autowired
    private OlympicSportRepositorySpringData olympicSportRepository;

    @Autowired
    private AthleteRepositorySpringData athleteRepository;

    private Athlete athlete;
    private OlympicSport sport;

    @BeforeEach
    void setUp() {
        athlete = new Athlete("Service Test Athlete", true, LocalDate.now(), "img.png", 1.80, null);
        athlete = athleteRepository.save(athlete);
        sport = new OlympicSport("Service Test Sport", null, null);
    }

    @Test
    void saveSportWithValidMedalistShouldSucceed() {
        Medalist medalist = new Medalist(athlete, null, Medal.SILVER);
        sport.setMedalists(new HashSet<>(List.of(medalist)));
        olympicSportService.save(sport);
        assertNotNull(sport.getId());
        OlympicSport savedSport = olympicSportRepository.findById(sport.getId()).orElseThrow();
        assertEquals(1, savedSport.getMedalists().size());
        assertEquals("Service Test Athlete", savedSport.getMedalists().iterator().next().getAthlete().getName());
        Athlete updatedAthlete = athleteRepository.findById(athlete.getId()).orElseThrow();
        assertTrue(updatedAthlete.getMedalists().stream().anyMatch(m -> m.getSport().getId().equals(sport.getId())));
    }

    @Test
    void saveSportWithNonExistentAthleteShouldFail() {
        Athlete nonExistentAthlete = new Athlete();
        nonExistentAthlete.setId(9999);
        Medalist medalist = new Medalist(nonExistentAthlete, null, Medal.BRONZE);
        sport.setMedalists(new HashSet<>(List.of(medalist)));
        assertThrows(IllegalArgumentException.class, () -> {
            olympicSportService.save(sport);
        });
    }

    @Test
    void deleteSportShouldCleanUpAthleteMedals() {
        Medalist medalist = new Medalist(athlete, sport, Medal.GOLD);
        sport.addMedalist(medalist);
        olympicSportService.save(sport);
        
        Integer sportId = sport.getId();
        assertTrue(athleteRepository.findById(athlete.getId()).get().getMedalists().size() > 0);
        olympicSportService.deleteById(sportId);
        assertFalse(olympicSportRepository.findById(sportId).isPresent());
        Athlete updatedAthlete = athleteRepository.findById(athlete.getId()).orElseThrow();
        assertTrue(updatedAthlete.getMedalists().isEmpty(), "Athlete's medals should be empty after sport deletion");
    }
}
