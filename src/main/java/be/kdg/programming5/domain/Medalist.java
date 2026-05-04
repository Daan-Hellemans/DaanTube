package be.kdg.programming5.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "medalist")
public class Medalist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "athlete_id")
    private Athlete athlete;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sport_id")
    private OlympicSport sport;

    @Enumerated(EnumType.STRING)
    private Medal medal;

    private double score;

    public Medalist() {}

    public Medalist(Athlete athlete, OlympicSport sport, Medal medal) {
        this.athlete = athlete;
        this.sport = sport;
        this.medal = medal;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Athlete getAthlete() {
        return athlete;
    }

    public void setAthlete(Athlete athlete) {
        this.athlete = athlete;
    }

    public OlympicSport getSport() {
        return sport;
    }

    public void setSport(OlympicSport sport) {
        this.sport = sport;
    }

    public Medal getMedal() {
        return medal;
    }

    public void setMedal(Medal medal) {
        this.medal = medal;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Medalist medalist)) return false;
        return id != null && id.equals(medalist.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
