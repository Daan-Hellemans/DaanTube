package be.kdg.programming5.service;

import be.kdg.programming5.domain.Category;
import be.kdg.programming5.domain.OlympicSport;
import be.kdg.programming5.presentation.controllers.api.dto.OlympicSportDto;

import java.util.List;
import java.util.Optional;


public interface OlympicSportService {

    List<OlympicSport> getSports();
    List<OlympicSport> findByOptionalFilters(Category category, Integer year);
    void save(OlympicSport sport);
    Optional<OlympicSport> getOlympicSportById(Integer id);
    void deleteById(Integer id);
    Optional<OlympicSport> getOlympicSportByIdWithMedalists(Integer id);
    List<OlympicSport> searchSportsByName(String name);
    void importSportsAsync(byte[] bytes);
}
