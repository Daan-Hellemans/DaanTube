package be.kdg.programming5.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import be.kdg.programming5.domain.OlympicSport;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface OlympicSportRepository extends JpaRepository<OlympicSport, Integer> {

    @Query("""
        SELECT DISTINCT s
        FROM OlympicSport s
        LEFT JOIN FETCH s.medalists m
        LEFT JOIN FETCH m.athlete
        WHERE s.id = :id
    """)
    Optional<OlympicSport> findByIdWithMedalists(int id);
    @Query("""
    SELECT DISTINCT s
    FROM OlympicSport s
    LEFT JOIN FETCH s.medalists m
    LEFT JOIN FETCH m.athlete
""")
    List<OlympicSport> findAllWithMedalists();

        @Query("""
        SELECT DISTINCT s
        FROM OlympicSport s
        LEFT JOIN FETCH s.medalists m
        LEFT JOIN FETCH m.athlete
        WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%'))
    """)
    List<OlympicSport> findByNameContainingIgnoreCaseWithMedalists(String name);

}
