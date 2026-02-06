package be.kdg.programming5.repository;

import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import be.kdg.programming5.domain.Athlete;

import java.util.List;

@Repository
public interface AthleteRepositorySpringData extends JpaRepository<Athlete, Integer> {
    List<Athlete> findByActiveTrue();

    List<Athlete> findByCountryNameStartingWithIgnoreCase(String prefix);

    @Query("SELECT a FROM Athlete a WHERE a.height >= :minHeight AND a.height <= :maxHeight")
    List<Athlete> findByHeightRange(double minHeight, double maxHeight);
}
