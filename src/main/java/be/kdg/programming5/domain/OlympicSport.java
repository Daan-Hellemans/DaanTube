package be.kdg.programming5.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sport")
public class OlympicSport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private LocalDate eventDate;

    @Enumerated(EnumType.STRING)
    private Category category;

    @ManyToMany(mappedBy = "sports", fetch = FetchType.EAGER)
    private List<Athlete> winners = new ArrayList<>();
    public OlympicSport() {}

    public OlympicSport(String name, LocalDate eventDate, Category category, List<Athlete> winners) {
        this.name = name;
        this.eventDate = eventDate;
        this.category = category;
        this.winners = winners != null ? winners : new ArrayList<>();
    }

    public OlympicSport(int id, List<Athlete> winners, Category category, LocalDate eventDate, String name) {
        this.id = id;
        this.winners = winners != null ? winners : new ArrayList<>();
        this.category = category;
        this.eventDate = eventDate;
        this.name = name;
    }
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public List<Athlete> getWinners() { return winners; }
    public void setWinners(List<Athlete> winners) { this.winners = winners; }

    public void addWinner(Athlete athlete) {
        if (!winners.contains(athlete)) {
            winners.add(athlete);
        }
        if (!athlete.getSports().contains(this)) {
            athlete.getSports().add(this);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("OlympicSport {")
                .append("\n  ID: ").append(id)
                .append("\n  Name: ").append(name)
                .append("\n  Event Date: ").append(eventDate)
                .append("\n  Category: ").append(category)
                .append("\n  Winners: ");
        if (winners != null && !winners.isEmpty()) {
            for (Athlete a : winners) sb.append(a.getName()).append(", ");
            sb.delete(sb.length() - 2, sb.length());
        } else {
            sb.append("None");
        }
        sb.append("\n}");
        return sb.toString();
    }
}
