package be.kdg.programming5.service;

import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Medalist;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface MedalistService{
    List<Medalist> getMedalistsByAthlete(Athlete athlete);

}
