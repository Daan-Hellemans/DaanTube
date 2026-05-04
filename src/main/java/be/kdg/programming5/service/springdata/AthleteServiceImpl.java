package be.kdg.programming5.service.springdata;

import be.kdg.programming5.domain.Medalist;
import be.kdg.programming5.domain.OlympicSport;
import be.kdg.programming5.repository.MedalistRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.repository.AthleteRepository;
import be.kdg.programming5.service.AthleteService;

import java.util.List;
import java.util.Optional;

@Service
public class AthleteServiceImpl implements AthleteService {

    private final AthleteRepository athleteRepository;
    private final MedalistRepository medalistRepository;

    public AthleteServiceImpl(AthleteRepository athleteRepository,
                                       MedalistRepository medalistRepository) {
        this.athleteRepository = athleteRepository;
        this.medalistRepository = medalistRepository;
    }

    @Override
    @Transactional
    public List<OlympicSport> getSportsByAthlete(Athlete athlete) {
        return athleteRepository.findByIdWithDetails(athlete.getId())
                .map(fullAthlete -> fullAthlete.getMedalists().stream()
                        .map(Medalist::getSport)
                        .distinct()
                        .toList())
                .orElse(List.of());
    }

    @Override
    public List<Athlete> getAthletes() {
        return athleteRepository.findAllWithCountryAndMedals();
    }

    @Override
    public Optional<Athlete> getAthleteById(int id) {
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
        athleteRepository.findByIdWithDetails(id).ifPresent(athlete -> {
            medalistRepository.deleteAll(athlete.getMedalists());
            athleteRepository.delete(athlete);
        });
    }

}