package be.kdg.programming5.service.springdata;

import jakarta.transaction.Transactional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.repository.AthleteRepositorySpringData;
import be.kdg.programming5.service.AthleteService;

import java.util.List;

@Service
public class AthleteServiceSpringDataJpa implements AthleteService {

    private final AthleteRepositorySpringData athleteRepository;

    public AthleteServiceSpringDataJpa(AthleteRepositorySpringData athleteRepository) {
        this.athleteRepository = athleteRepository;
    }

    @Override
    public List<Athlete> getAthletes() {
        return athleteRepository.findAll();
    }

    @Override
    public Athlete getAthleteById(int id) {
        return athleteRepository.findById(id).orElse(null);
    }

    @Override
    public void save(Athlete athlete) {
        athleteRepository.save(athlete);
    }

    @Override
    public List<Athlete> findByCountryName(String countryName) {
        return athleteRepository.findAll()
                .stream()
                .filter(a -> a.getCountry() != null &&
                        a.getCountry().getName().toLowerCase()
                                .startsWith(countryName.toLowerCase()))
                .toList();
    }
    @Override
    public List<Athlete> findActiveAthletes() {
        return athleteRepository.findByActiveTrue();
    }

    @Override
    public List<Athlete> findByHeightRange(double min, double max) {
        return athleteRepository.findByHeightRange(min, max);
    }

    @Override
    @Transactional
    public void deleteById(int id) {
        athleteRepository.deleteById(id);
    }


}
