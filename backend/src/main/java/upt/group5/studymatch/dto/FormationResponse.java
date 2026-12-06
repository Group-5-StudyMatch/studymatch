package upt.group5.studymatch.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

import upt.group5.studymatch.model.FormationStrategy;

public class FormationResponse {

    private final Long id;
    private final String name;
    private final FormationStrategy strategy;
    private final LocalDateTime createdAt;
    private final Long createdBy;

    // stores all students originally selected for the formation
    private final List<Long> selectedStudentIds;

    // stores the students excluded during matching
    private final List<ExcludedStudentResponse> excludedStudents;

    // stores the generated groups and their members
    private final List<StudyGroupResponse> groups;

    // stores the average score of the generated groups
    private final BigDecimal overallScore;

    // indicates whether groups have already been generated
    private final boolean generated;

    public FormationResponse(
            Long id,
            String name,
            FormationStrategy strategy,
            LocalDateTime createdAt,
            Long createdBy,
            List<Long> selectedStudentIds,
            List<ExcludedStudentResponse> excludedStudents,
            List<StudyGroupResponse> groups) {

        this.id = id;
        this.name = name;
        this.strategy = strategy;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.selectedStudentIds = List.copyOf(selectedStudentIds);
        this.excludedStudents = List.copyOf(excludedStudents);
        this.groups = List.copyOf(groups);
        this.generated = !this.groups.isEmpty();
        this.overallScore = calculateOverallScore();
    }

    // calculates the average score of all generated groups
    private BigDecimal calculateOverallScore() {
        if (groups.isEmpty()) {
            return null;
        }

        BigDecimal total = BigDecimal.ZERO;

        for (StudyGroupResponse group : groups) {
            if (group.getScore() == null) {
                return null;
            }

            total = total.add(group.getScore());
        }

        return total.divide(
                BigDecimal.valueOf(groups.size()),
                4,
                RoundingMode.HALF_UP
        );
    }

    private Long courseUnitId;
    private String courseUnitName;
    private LocalDateTime completedAt;

    public FormationResponse withActivity(upt.group5.studymatch.model.Formation formation) {
        var unit = formation.getCourseUnit();
        this.courseUnitId = unit == null ? null : unit.getId();
        this.courseUnitName = unit == null ? null : unit.getName();
        this.completedAt = formation.getCompletedAt();
        return this;
    }

    public Long getCourseUnitId() { return courseUnitId; }
    public String getCourseUnitName() { return courseUnitName; }
    public LocalDateTime getCompletedAt() { return completedAt; }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public FormationStrategy getStrategy() {
        return strategy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public List<Long> getSelectedStudentIds() {
        return selectedStudentIds;
    }

    public List<ExcludedStudentResponse> getExcludedStudents() {
        return excludedStudents;
    }

    public List<StudyGroupResponse> getGroups() {
        return groups;
    }

    public BigDecimal getOverallScore() {
        return overallScore;
    }

    public boolean isGenerated() {
        return generated;
    }
}