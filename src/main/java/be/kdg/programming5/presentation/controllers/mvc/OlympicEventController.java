package be.kdg.programming5.presentation.controllers.mvc;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.domain.Category;
import be.kdg.programming5.domain.Medalist;
import be.kdg.programming5.domain.OlympicSport;
import be.kdg.programming5.domain.Medal;
import be.kdg.programming5.exception.SportEventNotFoundException;
import be.kdg.programming5.presentation.controllers.mvc.viewmodels.OlympicSportViewModel;
import be.kdg.programming5.service.AthleteService;
import be.kdg.programming5.service.OlympicSportService;

import java.util.List;

@Controller
@RequestMapping("/sportevents")
public class OlympicEventController {

    private final OlympicSportService olympicSportService;
    private final AthleteService athleteService;

    public OlympicEventController(OlympicSportService olympicSportService,
                                  AthleteService athleteService) {
        this.olympicSportService = olympicSportService;
        this.athleteService = athleteService;
    }

    @GetMapping
    public String showSports(@RequestParam(required = false) String category, Model model) {
        List<OlympicSport> sports = olympicSportService.getSports();

        if (category != null && !category.isBlank()) {
            String categoryUpper = category.toUpperCase();
            sports = sports.stream()
                    .filter(s -> s.getCategory() != null &&
                            s.getCategory().name().startsWith(categoryUpper))
                    .toList();
        }

        model.addAttribute("sports", sports);
        model.addAttribute("categoryFilter", category);
        model.addAttribute("categories", Category.values());
        return "sportevents";
    }

    @GetMapping("/add")
    public String showAddSportForm(Model model) {
        model.addAttribute("sportForm", new OlympicSportViewModel());
        model.addAttribute("categories", Category.values());
        model.addAttribute("allAthletes", athleteService.getAthletes());
        model.addAttribute("medals", Medal.values());
        return "addsportevent";
    }

    @PostMapping("/add")
    public String addSport(@ModelAttribute("sportForm") @Valid OlympicSportViewModel form,
                           BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", Category.values());
            model.addAttribute("allAthletes", athleteService.getAthletes());
            model.addAttribute("medals", Medal.values());
            return "addsportevent";
        }

        OlympicSport sport = new OlympicSport();
        sport.setName(form.getName());
        sport.setEventDate(form.getEventDate());
        sport.setCategory(Category.valueOf(form.getCategory().toUpperCase()));

        if (form.getWinnerIds() != null && form.getWinnerMedals() != null) {
            for (int i = 0; i < form.getWinnerIds().size(); i++) {
                Integer athleteId = form.getWinnerIds().get(i);
                Medal medal = form.getWinnerMedals().get(i);

                Athlete athlete = athleteService.getAthleteById(athleteId);
                if (athlete != null) {
                    Medalist medalist = new Medalist();
                    medalist.setAthlete(athlete);
                    medalist.setSport(sport);
                    medalist.setMedal(medal);
                    medalist.setScore(form.getWinnerScores() != null ? form.getWinnerScores().get(i) : 0.0);

                    sport.addMedalist(medalist);
                    athlete.getMedalists().add(medalist);
                }
            }
        }

        olympicSportService.save(sport);

        return "redirect:/sportevents";
    }
    @GetMapping("/{id}")
    public String showSportDetails(@PathVariable int id, Model model) {
        OlympicSport sport = olympicSportService.getOlympicSportByIdWithMedalists(id);

        if (sport == null) {
            throw new SportEventNotFoundException("Sport event with ID " + id + " not found");
        }

        model.addAttribute("sport", sport);
        return "sportevent";
    }

    @PostMapping("/{id}/delete")
    public String deleteSportEvent(@PathVariable int id) {
        OlympicSport sport = olympicSportService.getOlympicSportByIdWithMedalists(id);
        if (sport == null) {
            throw new SportEventNotFoundException("Sport event with ID " + id + " not found");
        }
        olympicSportService.deleteById(id);
        return "redirect:/sportevents";
    }
}
