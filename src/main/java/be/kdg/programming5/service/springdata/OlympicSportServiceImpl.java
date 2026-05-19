package be.kdg.programming5.service.springdata;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Category;
import be.kdg.programming5.domain.Medal;
import be.kdg.programming5.domain.Medalist;
import be.kdg.programming5.domain.OlympicSport;
import be.kdg.programming5.repository.AthleteRepository;
import be.kdg.programming5.repository.MedalistRepository;
import be.kdg.programming5.repository.OlympicSportRepository;
import be.kdg.programming5.service.OlympicSportService;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
public class OlympicSportServiceImpl implements OlympicSportService {

    private final Logger logger = Logger.getLogger(this.getClass().getName());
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
    @CacheEvict(value = "sportSearch", allEntries = true)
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
    @CacheEvict(value = "sportSearch", allEntries = true)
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
    @Cacheable(value = "sportSearch", key = "#name.toLowerCase()")
    public List<OlympicSport> searchSportsByName(String name) {
        logger.info("Database hit: searchSportsByName called for '" + name + "'");
        return olympicSportRepository.findByNameContainingIgnoreCaseWithMedalists(name);
    }

    @Override
    @Async
    public void importSportsAsync(byte[] bytes) {
        logger.info("Background thread " + Thread.currentThread().getName() + " started processing CSV upload...");
        String csvContent = new String(bytes, StandardCharsets.UTF_8);
        String[] lines = csvContent.split("\\r?\\n");
        boolean isFirst = true;
        int count = 0;

        for (String line : lines) {
            if (line.isBlank()) continue;
            String[] parts = line.split(",");
            if (parts.length < 3) {
                logger.warning("Skipping malformed line: " + line);
                continue;
            }
            String name = parts[0].trim();
            String eventDateStr = parts[1].trim();
            String categoryStr = parts[2].trim();

            if (isFirst && name.equalsIgnoreCase("name") && eventDateStr.equalsIgnoreCase("eventDate") && categoryStr.equalsIgnoreCase("category")) {
                isFirst = false;
                continue;
            }
            isFirst = false;

            try {
                LocalDate eventDate = LocalDate.parse(eventDateStr);
                Category category = Category.valueOf(categoryStr.toUpperCase());
                OlympicSport sport = new OlympicSport(name, eventDate, category);

                // Parse optional medalists (4th column)
                if (parts.length >= 4) {
                    String medalistsStr = parts[3].trim();
                    if (!medalistsStr.isEmpty()) {
                        String[] medalistParts = medalistsStr.split(";");
                        for (String mPart : medalistParts) {
                            String[] mFields = mPart.split(":");
                            if (mFields.length >= 3) {
                                int athleteId = Integer.parseInt(mFields[0].trim());
                                Medal medal = Medal.valueOf(mFields[1].trim().toUpperCase());
                                double score = Double.parseDouble(mFields[2].trim());

                                Athlete athlete = athleteRepository.findById(athleteId).orElse(null);
                                if (athlete != null) {
                                    Medalist medalist = new Medalist();
                                    medalist.setAthlete(athlete);
                                    medalist.setMedal(medal);
                                    medalist.setScore(score);
                                    sport.addMedalist(medalist);
                                } else {
                                    logger.warning("Athlete with ID " + athleteId + " not found. Skipping medalist.");
                                }
                            }
                        }
                    }
                }

                // Simulate long processing time during development
                Thread.sleep(1000);

                save(sport);
                count++;
                logger.info("Successfully imported Olympic sport event with " + sport.getMedalists().size() + " medalists: " + name);
            } catch (InterruptedException e) {
                logger.severe("Asynchronous import interrupted: " + e.getMessage());
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                logger.warning("Error processing CSV line '" + line + "': " + e.getMessage());
            }
        }
        logger.info("Finished CSV import. Successfully created " + count + " new records in the database.");
    }
}
