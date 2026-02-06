package be.kdg.programming5.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
@DiscriminatorValue("JUNIOR")
public class JuniorAthlete extends Athlete {

    private String school;
    private String guardianName;

    @Enumerated(EnumType.STRING)
    private CompetitionLevel maxCompetitionLevel;

    public JuniorAthlete() {}

    public JuniorAthlete(String school, String guardianName, CompetitionLevel maxCompetitionLevel) {
        this.school = school;
        this.guardianName = guardianName;
        this.maxCompetitionLevel = maxCompetitionLevel;
    }

    public String getSchool() {
        return school;
    }

    public void setSchool(String school) {
        this.school = school;
    }

    public String getGuardianName() {
        return guardianName;
    }

    public void setGuardianName(String guardianName) {
        this.guardianName = guardianName;
    }

    public CompetitionLevel getMaxCompetitionLevel() {
        return maxCompetitionLevel;
    }

    public void setMaxCompetitionLevel(CompetitionLevel maxCompetitionLevel) {
        this.maxCompetitionLevel = maxCompetitionLevel;
    }
}
