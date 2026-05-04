package be.kdg.programming5.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "athlete")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "athlete_type", discriminatorType = DiscriminatorType.STRING)
@DiscriminatorValue("SENIOR")
public class Athlete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;
    private boolean active;
    private LocalDate birthDate;
    private String picture;
    private double height;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_id", nullable = true)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Country country;

    @OneToMany(mappedBy = "athlete", fetch = FetchType.LAZY)
    private Set<Medalist> medalists = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    private User user;


    public Athlete() {}

    public Athlete(String name, boolean active, LocalDate birthDate, String picture, double height, Country country) {
        this.name = name;
        this.active = active;
        this.birthDate = birthDate;
        this.picture = picture;
        this.height = height;
        this.country = country;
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

    public Set<Medalist> getMedalists() { return medalists; }
    public void setMedalists(Set<Medalist> medals) { this.medalists = medals; }

    public void addMedal(Medalist medal) {
        medalists.add(medal);
        medal.setAthlete(this);
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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
                .append("\n  Medals: ");
        if (!medalists.isEmpty()) {
            for (Medalist m : medalists) {
                sb.append(m.getSport().getName())
                        .append(" (").append(m.getMedal()).append("), ");
            }
            sb.setLength(sb.length() - 2);
        } else {
            sb.append("None");
        }
        sb.append("\n}");
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Athlete athlete)) return false;
        return id != null && id.equals(athlete.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
