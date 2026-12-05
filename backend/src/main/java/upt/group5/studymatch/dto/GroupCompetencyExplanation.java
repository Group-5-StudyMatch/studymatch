package upt.group5.studymatch.dto;

import java.util.List;

/** Explanation of one competency using the same normalized scores as matching. */
public record GroupCompetencyExplanation(
        int competencyIndex,
        Long skillId,
        String skillName,
        double maxScore,
        Double documentedMaxScore,
        boolean weakSpot,
        int missingEvidenceCount,
        List<Long> strongestStudentIds) {

    public GroupCompetencyExplanation {
        strongestStudentIds = List.copyOf(strongestStudentIds);
    }
}
