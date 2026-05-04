package be.kdg.programming5.service.springdata;

import be.kdg.programming5.domain.Medalist;
import be.kdg.programming5.domain.OlympicSport;
import be.kdg.programming5.repository.MedalistRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.repository.AthleteRepositorySpringData;
import be.kdg.programming5.service.AthleteService;

import java.util.List;

@Service
public class AthleteServiceSpringDataJpa implements AthleteService {

    private final AthleteRepositorySpringData athleteRepository;
    private final MedalistRepository medalistRepository;

    public AthleteServiceSpringDataJpa(AthleteRepositorySpringData athleteRepository,
                                       MedalistRepository medalistRepository) {
        this.athleteRepository = athleteRepository;
        this.medalistRepository = medalistRepository;
    }

    @Override
    @Transactional
    public List<OlympicSport> getSportsByAthlete(Athlete athlete) {
        Athlete fullAthlete = athleteRepository.findByIdWithDetails(athlete.getId());
        if (fullAthlete == null) return List.of();
        return fullAthlete.getMedalists().stream()
                .map(Medalist::getSport)
                .distinct()
                .toList();
    }

    @Override
    public List<Athlete> getAthletes() {
        return athleteRepository.findAllWithCountryAndMedals();
    }

    @Override
    public Athlete getAthleteById(int id) {
        return athleteRepository.findByIdWithDetails(id);
    }

    @Override
    public List<Athlete> findActiveAthletes() {
        return athleteRepository.findByActiveTrue();
    }

    @Override
    public List<Athlete> findByHeightRange(double min, double max) {
        return athleteRepository.findByHeightRangeWithCountry(min, max);
    }

    @Override
    public void save(Athlete athlete) {
        athleteRepository.save(athlete);
    }

    @Override
    @Transactional
    public void deleteById(int id) {
        Athlete athlete = athleteRepository.findByIdWithDetails(id);
        if (athlete != null) {
            medalistRepository.deleteAll(athlete.getMedalists());
            athleteRepository.delete(athlete);
        }
    }

}