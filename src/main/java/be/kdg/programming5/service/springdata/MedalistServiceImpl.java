package be.kdg.programming5.service.springdata;

import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Medalist;
import be.kdg.programming5.repository.MedalistRepository;
import be.kdg.programming5.service.MedalistService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MedalistServiceImpl implements MedalistService {
    private final MedalistRepository medalistRepository;

    public MedalistServiceImpl(MedalistRepository medalistRepository) {
        this.medalistRepository = medalistRepository;
    }

    @Override
    public List<Medalist> getMedalistsByAthlete(Athlete athlete) {
        return medalistRepository.findByAthlete(athlete);
    }
}
