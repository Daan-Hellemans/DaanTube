package be.kdg.programming5.presentation.controllers.api;

import be.kdg.programming5.service.OlympicSportService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/olympicevents")
public class OlympicEventsController {
    private final OlympicSportService sportService;
    public OlympicEventsController(OlympicSportService sportService) {
        this.sportService = sportService;
    }
}
