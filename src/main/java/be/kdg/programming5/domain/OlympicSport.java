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

    @OneToMany(mappedBy = "sport", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Medalist> medalists = new ArrayList<>();

    public OlympicSport() {}

    public OlympicSport(String name, LocalDate eventDate, Category category) {
        this.name = name;
        this.eventDate = eventDate;
        this.category = category;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public List<Medalist> getMedalists() { return medalists; }
    public void setMedalists(List<Medalist> medalists) { this.medalists = medalists; }

    public void addMedalist(Medalist medalist) {
        medalists.add(medalist);
        medalist.setSport(this);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("OlympicSport {")
                .append("\n  ID: ").append(id)
                .append("\n  Name: ").append(name)
                .append("\n  Event Date: ").append(eventDate)
                .append("\n  Category: ").append(category)
                .append("\n  Medalists: ");
        if (!medalists.isEmpty()) {
            for (Medalist m : medalists) {
                sb.append(m.getAthlete().getName())
                        .append(" (").append(m.getMedal()).append("), ");
            }
            sb.setLength(sb.length() - 2);
        } else {
            sb.append("None");
        }
        sb.append("\n}");
        return sb.toString();
    }
}
