package upt.group5.studymatch.dto;

import java.time.LocalDateTime;

import upt.group5.studymatch.model.FormationStrategy;

public class FormationSummaryResponse {

    private final Long id;
    private final String name;
    private final FormationStrategy strategy;
    private final LocalDateTime createdAt;
    private final Long createdBy;

    // display name of the creator, null when it is unknown
    private final String createdByName;

    // stores the number of selected students
    private final int selectedStudentCount;

    // stores the number of excluded students
    private final int excludedStudentCount;

    // stores the number of generated groups
    private final int groupCount;

    // indicates whether groups have already been generated
    private final boolean generated;

    public FormationSummaryResponse(
            Long id,
            String name,
            FormationStrategy strategy,
            LocalDateTime createdAt,
            Long createdBy,
            int selectedStudentCount,
            int excludedStudentCount,
            int groupCount) {

        this(
                id,
                name,
                strategy,
                createdAt,
                createdBy,
                selectedStudentCount,
                excludedStudentCount,
                groupCount,
                null
        );
    }

    public FormationSummaryResponse(
            Long id,
            String name,
            FormationStrategy strategy,
            LocalDateTime createdAt,
            Long createdBy,
            int selectedStudentCount,
            int excludedStudentCount,
            int groupCount,
            String createdByName) {

        this.id = id;
        this.name = name;
        this.strategy = strategy;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.createdByName = createdByName;
        this.selectedStudentCount = selectedStudentCount;
        this.excludedStudentCount = excludedStudentCount;
        this.groupCount = groupCount;
        this.generated = groupCount > 0;
    }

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

    public String getCreatedByName() {
        return createdByName;
    }

    public int getSelectedStudentCount() {
        return selectedStudentCount;
    }

    public int getExcludedStudentCount() {
        return excludedStudentCount;
    }

    public int getGroupCount() {
        return groupCount;
    }

    public boolean isGenerated() {
        return generated;
    }
}