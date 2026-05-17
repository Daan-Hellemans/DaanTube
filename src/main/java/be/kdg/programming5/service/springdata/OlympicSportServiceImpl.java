package be.kdg.programming5.service.springdata;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Category;
import be.kdg.programming5.domain.Medalist;
import be.kdg.programming5.domain.OlympicSport;
import be.kdg.programming5.repository.AthleteRepository;
import be.kdg.programming5.repository.MedalistRepository;
import be.kdg.programming5.repository.OlympicSportRepository;
import be.kdg.programming5.service.OlympicSportService;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OlympicSportServiceImpl implements OlympicSportService {

    private final OlympicSportRepository olympicSportRepository;
    private final AthleteRepository athleteRepository;
    private final MedalistRepository medalistRepository;

    public OlympicSportServiceImpl(OlympicSportRepository olympicSportRepository,
                                            AthleteRepository athleteRepository,
                                            MedalistRepository medalistRepository) {
        this.olympicSportRepository = olympicSportRepository;
        this.athleteRepository = athleteRepository;
        this.medalistRepository = medalistRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OlympicSport> getSports() {
        return olympicSportRepository.findAllWithMedalists();
    }

    @Override
    public Optional<OlympicSport> getOlympicSportById(Integer id) {
        return olympicSportRepository.findById(id);
    }

    @Override
    @Transactional
    public void save(OlympicSport sport) {
        OlympicSport savedSport = olympicSportRepository.save(sport);
        if (sport.getMedalists() != null) {
            sport.getMedalists().forEach(medal -> {
                Athlete managedAthlete = athleteRepository.findById(medal.getAthlete().getId())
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
        return olympicSportRepository.findAll().stream()
                .filter(sport -> (category == null || sport.getCategory() == category) &&
                        (year == null || (sport.getEventDate() != null && sport.getEventDate().getYear() == year)))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        olympicSportRepository.findByIdWithMedalists(id).ifPresent(sport -> {
            if (sport.getMedalists() != null) {
                sport.getMedalists().forEach(m -> {
                    if (m.getAthlete() != null) {
                        m.getAthlete().getMedalists().remove(m);
                    }
                });
                medalistRepository.deleteAll(sport.getMedalists());
            }
            olympicSportRepository.deleteById(id);
        });
    }

    @Override
    public Optional<OlympicSport> getOlympicSportByIdWithMedalists(Integer id) {
        return olympicSportRepository.findByIdWithMedalists(id);
    }

    @Override
    public List<OlympicSport> searchSportsByName(String name) {
        return olympicSportRepository.findByNameContainingIgnoreCaseWithMedalists(name);
    }
}
