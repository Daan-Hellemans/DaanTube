package be.kdg.programming5.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "athlete")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(
        name = "athlete_type",
        discriminatorType = DiscriminatorType.STRING
)
@DiscriminatorValue("SENIOR")
public class Athlete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
    private boolean active;
    private LocalDate birthDate;
    private String picture;
    private double height;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "country_id")
    private Country country;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "athlete_sport",
            joinColumns = @JoinColumn(name = "athlete_id"),
            inverseJoinColumns = @JoinColumn(name = "sport_id")
    )
    private List<OlympicSport> sports = new ArrayList<>();

    public Athlete() {}
    public Athlete(String name, boolean active, LocalDate birthDate, String picture, double height, Country country, List<OlympicSport> sports) {
        this.name = name;
        this.active = active;
        this.birthDate = birthDate;
        this.picture = picture;
        this.height = height;
        this.country = country;
        this.sports = sports != null ? sports : new ArrayList<>();
    }
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public String getPicture() { return picture; }
    public void setPicture(String picture) { this.picture = picture; }

    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }

    public Country getCountry() { return country; }
    public void setCountry(Country country) { this.country = country; }

    public List<OlympicSport> getSports() { return sports; }
    public void setSports(List<OlympicSport> sports) { this.sports = sports; }

    public void addSport(OlympicSport sport) {
        if (!sports.contains(sport)) {
            sports.add(sport);
        }
        if (sport.getWinners() == null) {
            sport.setWinners(new ArrayList<>());
        }
        if (!sport.getWinners().contains(this)) {
            sport.getWinners().add(this);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Athlete {")
                .append("\n ID: ").append(id)
                .append("\n  Name: ").append(name)
                .append("\n  Active: ").append(active)
                .append("\n  Birth Date: ").append(birthDate)
                .append("\n  Height: ").append(height).append(" m")
                .append("\n  Country: ").append(country != null ? country.getName() : "None")
                .append("\n  Sports: ");
        if (sports != null && !sports.isEmpty()) {
            for (OlympicSport sport : sports) {
                sb.append(sport.getName()).append(", ");
            }
            sb.setLength(sb.length() - 2);
        } else {
            sb.append("None");
        }
        sb.append("\n}");
        return sb.toString();
    }
}
