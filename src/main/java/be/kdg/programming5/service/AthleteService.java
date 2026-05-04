package be.kdg.programming5.service;

import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.OlympicSport;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

public interface AthleteService {
    List<Athlete> getAthletes();
    Optional<Athlete> getAthleteById(int id);
    List<Athlete> findActiveAthletes();
    List<Athlete> findByHeightRange(double min, double max);
    List<OlympicSport> getSportsByAthlete(Athlete athlete);
    void save(Athlete athlete);
    void deleteById(int id);
}
