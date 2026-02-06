package be.kdg.programming5.presentation.controllers;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@SessionScope
public class SessionHistoryController {

    private final List<String> history = new ArrayList<>();

    public void add(String page) {
        history.add(LocalDateTime.now() + ": " + page);
    }

    public List<String> getHistory() {
        return history;
    }
}

