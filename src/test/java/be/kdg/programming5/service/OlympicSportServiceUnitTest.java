package be.kdg.programming5.service;

import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Medalist;
import be.kdg.programming5.domain.OlympicSport;
import be.kdg.programming5.repository.AthleteRepository;
import be.kdg.programming5.repository.MedalistRepository;
import be.kdg.programming5.repository.OlympicSportRepository;
import be.kdg.programming5.service.springdata.OlympicSportServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OlympicSportServiceUnitTest {

    @Mock
    private OlympicSportRepository olympicSportRepository;

    @Mock
    private AthleteRepository athleteRepository;

    @Mock
    private MedalistRepository medalistRepository;

    @InjectMocks
    private OlympicSportServiceImpl olympicSportService;

    @Test
    void saveShouldSucceedWhenAthleteExists() {
        OlympicSport sport = new OlympicSport();
        Athlete athlete = new Athlete();
        athlete.setId(1);
        Medalist medalist = new Medalist();
        medalist.setAthlete(athlete);
        sport.setMedalists(Set.of(medalist));

        when(olympicSportRepository.save(sport)).thenReturn(sport);
        when(athleteRepository.findById(1)).thenReturn(Optional.of(athlete));

        olympicSportService.save(sport);

        verify(medalistRepository).save(medalist);
        verify(olympicSportRepository).save(sport);
    }

    @Test
    void saveShouldThrowExceptionWhenAthleteDoesNotExist() {
        OlympicSport sport = new OlympicSport();
        Athlete athlete = new Athlete();
        athlete.setId(999);
        Medalist medalist = new Medalist();
        medalist.setAthlete(athlete);
        sport.setMedalists(Set.of(medalist));

        when(olympicSportRepository.save(sport)).thenReturn(sport);
        when(athleteRepository.findById(999)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> olympicSportService.save(sport));
        verify(medalistRepository, never()).save(any());
    }

    @Test
    void deleteByIdShouldCleanUpMedalists() {
        int id = 1;
        OlympicSport sport = new OlympicSport();
        Medalist medalist = new Medalist();
        sport.setMedalists(Set.of(medalist));

        when(olympicSportRepository.findByIdWithMedalists(id)).thenReturn(Optional.of(sport));
        olympicSportService.deleteById(id);
        verify(medalistRepository).deleteAll(sport.getMedalists());
        verify(olympicSportRepository).deleteById(id);
    }
}
