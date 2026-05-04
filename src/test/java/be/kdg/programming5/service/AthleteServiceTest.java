package be.kdg.programming5.service;

import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Medal;
import be.kdg.programming5.domain.Medalist;
import be.kdg.programming5.domain.OlympicSport;
import be.kdg.programming5.repository.AthleteRepositorySpringData;
import be.kdg.programming5.repository.MedalistRepository;
import be.kdg.programming5.repository.OlympicSportRepositorySpringData;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AthleteServiceTest {

    @Autowired
    private AthleteService athleteService;

    @Autowired
    private AthleteRepositorySpringData athleteRepository;

    @Autowired
    private MedalistRepository medalistRepository;

    @Autowired
    private OlympicSportRepositorySpringData sportRepository;

    @Autowired
    private EntityManager entityManager;

    private Athlete athlete;
    private OlympicSport sport;

    @BeforeEach
    void setUp() {
        athlete = new Athlete("Service Athlete", true, LocalDate.of(1995, 5, 5), "img.png", 1.90, null);
        athlete = athleteRepository.save(athlete);

        sport = new OlympicSport("Service Sport", null, null);
        sport = sportRepository.save(sport);

        Medalist medalist = new Medalist(athlete, sport, Medal.BRONZE);
        medalistRepository.save(medalist);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void deleteAthleteShouldCleanUpMedalists() {
        int athleteId = athlete.getId();
        assertFalse(medalistRepository.findByAthlete(athlete).isEmpty());
        athleteService.deleteById(athleteId);
        assertFalse(athleteRepository.findById(athleteId).isPresent());
        assertTrue(medalistRepository.findByAthlete(athlete).isEmpty());
    }

    @Test
    void getSportsByAthleteShouldHandleDetachedAthlete() {
        int athleteId = athlete.getId();
        Athlete detachedAthlete = new Athlete();
        detachedAthlete.setId(athleteId);
        List<OlympicSport> sports = athleteService.getSportsByAthlete(detachedAthlete);
        assertEquals(1, sports.size());
        assertEquals("Service Sport", sports.get(0).getName());
    }
}
