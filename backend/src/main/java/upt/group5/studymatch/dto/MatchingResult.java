package upt.group5.studymatch.dto;

import java.util.List;

import upt.group5.studymatch.model.FormationStrategy;

public class MatchingResult {

    private final FormationStrategy strategy;
    private final List<MatchingGroupResult> groups;
    private final List<Long> excludedStudentIds;
    private final double overallScore;

    public MatchingResult(
            FormationStrategy strategy,
            List<MatchingGroupResult> groups,
            List<Long> excludedStudentIds) {

        this.strategy = strategy;
        this.groups = List.copyOf(groups);
        this.excludedStudentIds = List.copyOf(excludedStudentIds);

        // calculate the average score of all groups
        this.overallScore = this.groups.stream()
                .mapToDouble(MatchingGroupResult::getScore)
                .average()
                .orElse(0.0);
    }

    public FormationStrategy getStrategy() {
        return strategy;
    }

    public List<MatchingGroupResult> getGroups() {
        return groups;
    }

    public List<Long> getExcludedStudentIds() {
        return excludedStudentIds;
    }

    public record Exclusion(Long studentId, String reason) {}

    public List<Exclusion> getExclusions() {
        return excludedStudentIds.stream()
                .map(id -> new Exclusion(id,
                        "No academic grades and no completed onboarding questionnaire."))
                .toList();
    }

    public double getOverallScore() {
        return overallScore;
    }
}
