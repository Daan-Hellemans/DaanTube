package be.kdg.programming5.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import be.kdg.programming5.domain.OlympicSport;

public interface OlympicSportRepositorySpringData extends JpaRepository<OlympicSport, Integer> {
}
