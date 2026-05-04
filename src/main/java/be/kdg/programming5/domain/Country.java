package be.kdg.programming5.domain;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "country")
public class Country {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @Column(name = "population")
    private int populationInMillion;

    private String image;

    private String officialRegistryCode;

    private String adminNotes;

    @Enumerated(EnumType.STRING)
    private Continent continent;

    @OneToMany(mappedBy = "country", fetch = FetchType.LAZY)
    private List<Athlete> athletes = new ArrayList<>();

    public Country() {}
    public Country(String name, int populationInMillion, String image, Continent continent, List<Athlete> athletes) {
        this.name = name;
        this.populationInMillion = populationInMillion;
        this.image = image;
        this.continent = continent;
        this.athletes = athletes != null ? athletes : new ArrayList<>();

            }

    public Country(int id, String name, int populationInMillion, Continent continent, List<Athlete> athletes) {
        this.id = id;
        this.name = name;
        this.populationInMillion = populationInMillion;
        this.continent = continent;
        this.athletes = athletes != null ? athletes : new ArrayList<>();
    }
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getPopulationInMillion() { return populationInMillion; }
    public void setPopulationInMillion(int populationInMillion) { this.populationInMillion = populationInMillion; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public Continent getContinent() { return continent; }
    public void setContinent(Continent continent) { this.continent = continent; }

    public List<Athlete> getAthletes() { return athletes; }
    public void setAthletes(List<Athlete> athletes) { this.athletes = athletes; }

    public String getOfficialRegistryCode() {
        return officialRegistryCode;
    }

    public void setOfficialRegistryCode(String officialRegistryCode) {
        this.officialRegistryCode = officialRegistryCode;
    }

    public String getAdminNotes() {
        return adminNotes;
    }

    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }

    public void addAthlete(Athlete athlete) {
        if (athletes == null) {
            athletes = new ArrayList<>();
        }
        if (!athletes.contains(athlete)) {
            athletes.add(athlete);
            if (athlete.getCountry() == null || !athlete.getCountry().equals(this)) {
                athlete.setCountry(this);
            }
        }
    }

    @PreRemove
    private void removeCountryFromAthletes() {
        if (athletes != null) {
            for (Athlete a : athletes) {
                a.setCountry(null);
            }
        }
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Country {")
                .append("\n ID: ").append(id)
                .append("\n Name: ").append(name)
                .append("\n Population (in millions): ").append(populationInMillion)
                .append("\n Continent: ").append(continent)
                .append("\n Athletes: ");
        if (athletes != null && !athletes.isEmpty()) {
            for (Athlete athlete : athletes) {
                sb.append(athlete.getName()).append(", ");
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
        if (!(o instanceof Country country)) return false;
        return id != null && id.equals(country.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
