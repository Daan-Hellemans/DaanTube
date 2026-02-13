package be.kdg.programming5.presentation.controllers.api;


import be.kdg.programming5.domain.Athlete;
import be.kdg.programming5.service.AthleteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/athletes")
public class AthletesController {
    private final AthleteService athleteService;
    public AthletesController(AthleteService athleteService) {
        this.athleteService = athleteService;
    }

}
