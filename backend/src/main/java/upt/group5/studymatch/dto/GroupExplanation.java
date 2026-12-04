package upt.group5.studymatch.dto;

import java.util.List;

/** Both matching indicators and the evidence behind the group's coverage. */
public record GroupExplanation(
        double coverageScore,
        double similarityScore,
        double weakThreshold,
        List<GroupCompetencyExplanation> competencies,
        List<GroupCompetencyExplanation> weakCompetencies,
        String summary) {

    public GroupExplanation {
        competencies = List.copyOf(competencies);
        weakCompetencies = List.copyOf(weakCompetencies);
    }
}
