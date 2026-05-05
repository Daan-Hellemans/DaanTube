package be.kdg.programming5.service;

import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Medalist;
import be.kdg.programming5.domain.OlympicSport;
import be.kdg.programming5.repository.AthleteRepository;
import be.kdg.programming5.repository.MedalistRepository;
import be.kdg.programming5.service.springdata.AthleteServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AthleteServiceUnitTest {

    @Mock
    private AthleteRepository athleteRepository;

    @Mock
    private MedalistRepository medalistRepository;

    @InjectMocks
    private AthleteServiceImpl athleteService;

    @Test
    void deleteByIdShouldCallDeleteWhenAthleteExists() {
        int id = 1;
        Athlete athlete = new Athlete();
        athlete.setId(id);
        Medalist medalist = new Medalist();
        athlete.setMedalists(Set.of(medalist));
        when(athleteRepository.findByIdWithDetails(id)).thenReturn(Optional.of(athlete));
        athleteService.deleteById(id);
        verify(medalistRepository).deleteAll(athlete.getMedalists());
        verify(athleteRepository).delete(athlete);
    }

    @Test
    void deleteByIdShouldNotCallDeleteWhenAthleteDoesNotExist() {
        int id = 1;
        when(athleteRepository.findByIdWithDetails(id)).thenReturn(Optional.empty());
        athleteService.deleteById(id);
        verify(medalistRepository, never()).deleteAll(any());
        verify(athleteRepository, never()).delete(any());
    }

    @Test
    void getSportsByAthleteShouldReturnSports() {
        int id = 1;
        Athlete athlete = new Athlete();
        athlete.setId(id);
        
        OlympicSport sport = new OlympicSport();
        sport.setName("100m");
        Medalist medalist = new Medalist();
        medalist.setSport(sport);
        
        Athlete fullAthlete = new Athlete();
        fullAthlete.setId(id);
        fullAthlete.setMedalists(Set.of(medalist));

        when(athleteRepository.findByIdWithDetails(id)).thenReturn(Optional.of(fullAthlete));
        List<OlympicSport> sports = athleteService.getSportsByAthlete(athlete);
        assertEquals(1, sports.size());
        assertEquals("100m", sports.get(0).getName());
    }

    @Test
    void getSportsByAthleteShouldReturnEmptyListWhenNotFound() {
        Athlete athlete = new Athlete();
        athlete.setId(999);
        when(athleteRepository.findByIdWithDetails(999)).thenReturn(Optional.empty());
        List<OlympicSport> sports = athleteService.getSportsByAthlete(athlete);
        assertTrue(sports.isEmpty());
    }
}
