package be.kdg.programming5.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import be.kdg.programming5.domain.Country;

public interface CountryRepositorySpringData extends JpaRepository<Country, Integer> {
}
