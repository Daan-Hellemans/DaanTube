package be.kdg.programming5.repository;

import be.kdg.programming5.domain.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CountryRepository extends JpaRepository<Country, Integer> {

    @Query("""
        SELECT DISTINCT c
        FROM Country c
        LEFT JOIN FETCH c.athletes
    """)
    List<Country> findAllWithAthletes();
    @Query("""
        SELECT c
        FROM Country c
        LEFT JOIN FETCH c.athletes
        WHERE c.id = :id
    """)
    Optional<Country> findByIdWithAthletes(int id);

    @Query("""
    SELECT DISTINCT c
    FROM Country c
    LEFT JOIN FETCH c.athletes a
    LEFT JOIN FETCH a.medalists m
    LEFT JOIN FETCH m.sport
""")
    List<Country> findAllWithAthletesAndMedals();

    @Query("""
    SELECT c
    FROM Country c
    LEFT JOIN FETCH c.athletes a
    LEFT JOIN FETCH a.medalists m
    LEFT JOIN FETCH m.sport
    WHERE c.id = :id
""")
    Optional<Country> findByIdWithAthletesAndMedals(@Param("id") int id);

    Optional<Country> findByName(String name);
}
