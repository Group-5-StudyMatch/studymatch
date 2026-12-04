package upt.group5.studymatch.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import upt.group5.studymatch.dto.GroupCompetencyExplanation;
import upt.group5.studymatch.dto.GroupExplanation;
import upt.group5.studymatch.model.FormationStrategy;
import upt.group5.studymatch.model.StudentCompetencyVector;

/** Explains a generated group without influencing the matching algorithm. */
public final class GroupExplanationCalculator {

    public static final double WEAK_THRESHOLD = 0.5;

    private GroupExplanationCalculator() {}

    public static GroupExplanation explain(List<StudentCompetencyVector> members,
                                           FormationStrategy strategy) {
        if (members == null || members.isEmpty() || strategy == null) {
            throw new IllegalArgumentException("Group members and strategy are required");
        }

        List<GroupCompetencyExplanation> competencies = new ArrayList<>();
        int competencyCount = members.get(0).getScores().size();

        for (int k = 0; k < competencyCount; k++) {
            var skill = members.get(0).getSkill(k);
            double maxScore = 0.0;
            Double documentedMax = null;
            int missing = 0;
            List<Long> strongest = new ArrayList<>();

            for (StudentCompetencyVector member : members) {
                // The catalog must have the same ordering for all students.
                if (!Objects.equals(skill, member.getSkill(k))) {
                    throw new IllegalArgumentException("Inconsistent competency catalog order");
                }
                maxScore = Math.max(maxScore, member.getScore(k));
                Double documented = member.getDocumentedScore(k);

                if (documented == null) {
                    missing++;
                } else if (documentedMax == null || documented > documentedMax) {
                    documentedMax = documented;
                    strongest.clear();
                    strongest.add(member.getStudentId());
                } else if (documented.doubleValue() == documentedMax.doubleValue()) {
                    strongest.add(member.getStudentId());
                }
            }

            strongest.sort(Long::compareTo);
            competencies.add(new GroupCompetencyExplanation(
                    k + 1, skill.id(), skill.name() == null ? "C" + (k + 1) : skill.name(),
                    maxScore, documentedMax, maxScore < WEAK_THRESHOLD, missing, strongest));
        }

        List<GroupCompetencyExplanation> weakCompetencies = competencies.stream()
                .filter(GroupCompetencyExplanation::weakSpot)
                .toList();

        double coverage = GroupScoreCalculator.calculateComplementaryScore(members);
        double similarity = GroupScoreCalculator.calculateSimilarScore(members);
        String summary = switch (strategy) {
            case COMPLEMENTARY -> "The matching score measures coverage: the mean of the highest score in each competency.";
            case SIMILAR -> "The matching score measures similarity: one minus the mean pairwise competency distance.";
        };
        summary += " " + (competencies.size() - weakCompetencies.size()) + " of "
                + competencies.size() + " competencies reach the coverage threshold.";
        if (competencies.stream().anyMatch(c -> c.missingEvidenceCount() > 0)) {
            summary += " Missing information is treated as zero for matching, not as evidence of low ability.";
        }

        return new GroupExplanation(coverage, similarity, WEAK_THRESHOLD,
                competencies, weakCompetencies, summary);
    }
}
