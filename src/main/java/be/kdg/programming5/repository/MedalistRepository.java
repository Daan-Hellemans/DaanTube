package be.kdg.programming5.repository;

import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Medalist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedalistRepository extends JpaRepository<Medalist, Integer> {
    List<Medalist> findByAthlete(Athlete athlete);
}