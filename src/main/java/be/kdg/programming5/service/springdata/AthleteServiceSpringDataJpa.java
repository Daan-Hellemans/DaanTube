package be.kdg.programming5.service.springdata;

import be.kdg.programming5.domain.Medalist;
import be.kdg.programming5.domain.OlympicSport;
import jakarta.transaction.Transactional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.repository.AthleteRepositorySpringData;
import be.kdg.programming5.service.AthleteService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import jakarta.transaction.Transactional;

@Service
public class AthleteServiceSpringDataJpa implements AthleteService {

    private final AthleteRepositorySpringData athleteRepository;

    public AthleteServiceSpringDataJpa(AthleteRepositorySpringData athleteRepository) {
        this.athleteRepository = athleteRepository;
    }

    @Override
    @Transactional
    public List<OlympicSport> getSportsByAthlete(Athlete athlete) {
        return athlete.getMedals().stream()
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
    public void deleteById(int id) {
        athleteRepository.deleteById(id);
    }

}