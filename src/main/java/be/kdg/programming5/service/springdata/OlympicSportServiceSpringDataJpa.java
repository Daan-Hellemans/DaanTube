package be.kdg.programming5.service.springdata;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Category;
import be.kdg.programming5.domain.Medalist;
import be.kdg.programming5.domain.OlympicSport;
import be.kdg.programming5.repository.AthleteRepositorySpringData;
import be.kdg.programming5.repository.OlympicSportRepositorySpringData;
import be.kdg.programming5.service.OlympicSportService;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OlympicSportServiceSpringDataJpa implements OlympicSportService {

    private final OlympicSportRepositorySpringData olympicSportRepositorySpringData;
    private final AthleteRepositorySpringData athleteRepositorySpringData;

    public OlympicSportServiceSpringDataJpa(OlympicSportRepositorySpringData olympicSportRepositorySpringData,
                                            AthleteRepositorySpringData athleteRepositorySpringData) {
        this.olympicSportRepositorySpringData = olympicSportRepositorySpringData;
        this.athleteRepositorySpringData = athleteRepositorySpringData;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OlympicSport> getSports() {
        return olympicSportRepositorySpringData.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public OlympicSport getOlympicSportById(Integer id) {
        return olympicSportRepositorySpringData.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public void save(OlympicSport sport) {
        if (sport.getMedalists() != null) {
            List<Medalist> managedMedalists = sport.getMedalists().stream()
                    .map(medal -> {
                        Athlete managedAthlete = athleteRepositorySpringData.findById(medal.getAthlete().getId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                        "Athlete not found: " + medal.getAthlete().getId()));
                        medal.setAthlete(managedAthlete);
                        medal.setSport(sport);

                        if (!managedAthlete.getMedals().contains(medal)) {
                            managedAthlete.getMedals().add(medal);
                        }
                        return medal;
                    })
                    .collect(Collectors.toList());

            sport.setMedalists(managedMedalists);
        }

        olympicSportRepositorySpringData.save(sport);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OlympicSport> findByOptionalFilters(Category category, Integer year) {
        return olympicSportRepositorySpringData.findAll().stream()
                .filter(sport -> (category == null || sport.getCategory() == category) &&
                        (year == null || (sport.getEventDate() != null && sport.getEventDate().getYear() == year)))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        OlympicSport sport = olympicSportRepositorySpringData.findById(id).orElse(null);
        if (sport != null) {
            if (sport.getMedalists() != null) {
                sport.getMedalists().forEach(m -> m.getAthlete().getMedals().remove(m));
            }
            olympicSportRepositorySpringData.deleteById(id);
        }
    }
    @Override
    @Transactional(readOnly = true)
    public OlympicSport getOlympicSportByIdWithMedalists(Integer id) {
        return olympicSportRepositorySpringData
                .findByIdWithMedalists(id)
                .orElse(null);
    }
}
