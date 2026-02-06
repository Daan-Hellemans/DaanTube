package be.kdg.programming5.service.springdata;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Category;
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
        if (sport.getWinners() != null) {
            List<Athlete> managedWinners = sport.getWinners().stream()
                    .map(a -> athleteRepositorySpringData.findById(a.getId())
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "Athlete not found: " + a.getId())))
                    .collect(Collectors.toList());

            sport.setWinners(managedWinners);
            for (Athlete a : managedWinners) {
                if (!a.getSports().contains(sport)) {
                    a.getSports().add(sport);
                }
            }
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
            if (sport.getWinners() != null) {
                sport.getWinners().forEach(a -> a.getSports().remove(sport));
            }
            olympicSportRepositorySpringData.deleteById(id);
        }
    }
}