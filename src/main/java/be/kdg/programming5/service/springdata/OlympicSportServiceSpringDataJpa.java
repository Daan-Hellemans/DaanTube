package be.kdg.programming5.service.springdata;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Category;
import be.kdg.programming5.domain.Medalist;
import be.kdg.programming5.domain.OlympicSport;
import be.kdg.programming5.repository.AthleteRepositorySpringData;
import be.kdg.programming5.repository.MedalistRepository;
import be.kdg.programming5.repository.OlympicSportRepositorySpringData;
import be.kdg.programming5.service.OlympicSportService;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OlympicSportServiceSpringDataJpa implements OlympicSportService {

    private final OlympicSportRepositorySpringData olympicSportRepositorySpringData;
    private final AthleteRepositorySpringData athleteRepositorySpringData;
    private final MedalistRepository medalistRepository;

    public OlympicSportServiceSpringDataJpa(OlympicSportRepositorySpringData olympicSportRepositorySpringData,
                                            AthleteRepositorySpringData athleteRepositorySpringData,
                                            MedalistRepository medalistRepository) {
        this.olympicSportRepositorySpringData = olympicSportRepositorySpringData;
        this.athleteRepositorySpringData = athleteRepositorySpringData;
        this.medalistRepository = medalistRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OlympicSport> getSports() {
        return olympicSportRepositorySpringData.findAllWithMedalists();
    }

    @Override
    public OlympicSport getOlympicSportById(Integer id) {
        return olympicSportRepositorySpringData.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public void save(OlympicSport sport) {
        OlympicSport savedSport = olympicSportRepositorySpringData.save(sport);
        if (sport.getMedalists() != null) {
            sport.getMedalists().forEach(medal -> {
                Athlete managedAthlete = athleteRepositorySpringData.findById(medal.getAthlete().getId())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Athlete not found: " + medal.getAthlete().getId()));
                medal.setAthlete(managedAthlete);
                medal.setSport(savedSport);
                medalistRepository.save(medal);

                if (!managedAthlete.getMedalists().contains(medal)) {
                    managedAthlete.getMedalists().add(medal);
                }
            });
        }
    }

    @Override
    public List<OlympicSport> findByOptionalFilters(Category category, Integer year) {
        return olympicSportRepositorySpringData.findAll().stream()
                .filter(sport -> (category == null || sport.getCategory() == category) &&
                        (year == null || (sport.getEventDate() != null && sport.getEventDate().getYear() == year)))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        OlympicSport sport = olympicSportRepositorySpringData.findByIdWithMedalists(id).orElse(null);
        if (sport != null) {
            if (sport.getMedalists() != null) {
                sport.getMedalists().forEach(m -> {
                    if (m.getAthlete() != null) {
                        m.getAthlete().getMedalists().remove(m);
                    }
                });
                medalistRepository.deleteAll(sport.getMedalists());
            }
            olympicSportRepositorySpringData.deleteById(id);
        }
    }
    @Override
        public OlympicSport getOlympicSportByIdWithMedalists(Integer id) {
        return olympicSportRepositorySpringData
                .findByIdWithMedalists(id)
                .orElse(null);
    }
}
