package be.kdg.programming5.presentation.controllers.mvc.viewmodels;


import be.kdg.programming5.domain.Medal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

public class OlympicSportViewModel {

    @NotBlank(message = "Event name is required")
    private String name;

    @NotNull(message = "Event date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate eventDate;

    private List<Medal> winnerMedals;
    private List<Double> winnerScores;

    @NotNull(message = "Category is required")
    private String category;

    private List<Integer> winnerIds;


    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public List<Integer> getWinnerIds() { return winnerIds; }
    public void setWinnerIds(List<Integer> winnerIds) { this.winnerIds = winnerIds; }

    public List<Medal> getWinnerMedals() {
        return winnerMedals;
    }

    public void setWinnerMedals(List<Medal> winnerMedals) {
        this.winnerMedals = winnerMedals;
    }

    public List<Double> getWinnerScores() {
        return winnerScores;
    }

    public void setWinnerScores(List<Double> winnerScores) {
        this.winnerScores = winnerScores;
    }
}

