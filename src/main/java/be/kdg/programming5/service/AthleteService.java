package be.kdg.programming5.service;

import be.kdg.programming5.domain.Athlete;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface AthleteService {
    List<Athlete> getAthletes();
    List<Athlete> findByCountryName(String countryName);
    void save(Athlete athlete);
    Athlete getAthleteById(int id);
    List<Athlete> findActiveAthletes();
    List<Athlete> findByHeightRange(double min, double max);
    void deleteById(int id);
}
