package be.kdg.programming5.repository;

import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import be.kdg.programming5.domain.Athlete;

import java.util.List;
import java.util.Optional;

@Repository
public interface AthleteRepository extends JpaRepository<Athlete, Integer> {

    List<Athlete> findByActiveTrue();

    @Query("""
        SELECT DISTINCT a
        FROM Athlete a
        LEFT JOIN FETCH a.country
    """)
    List<Athlete> findAllWithCountry();

    @Query("""
        SELECT DISTINCT a
        FROM Athlete a
        LEFT JOIN FETCH a.country
        LEFT JOIN FETCH a.user
        LEFT JOIN FETCH a.medalists m
        LEFT JOIN FETCH m.sport
        WHERE a.id = :id
    """)
    Optional<Athlete> findByIdWithDetails(int id);

    @Query("""
        SELECT DISTINCT a
        FROM Athlete a
        LEFT JOIN FETCH a.country
        WHERE a.height >= :minHeight AND a.height <= :maxHeight
    """)
    List<Athlete> findByHeightRangeWithCountry(double minHeight, double maxHeight);

    @Query("""
    SELECT DISTINCT a
    FROM Athlete a
    LEFT JOIN FETCH a.country
    LEFT JOIN FETCH a.medalists m
    LEFT JOIN FETCH m.sport
""")
    List<Athlete> findAllWithCountryAndMedals();
}
