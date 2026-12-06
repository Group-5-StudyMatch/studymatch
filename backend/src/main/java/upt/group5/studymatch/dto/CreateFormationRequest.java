package upt.group5.studymatch.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import upt.group5.studymatch.model.FormationStrategy;

public class CreateFormationRequest {

    // validates the formation name
    @NotBlank(message = "Formation name is required")
    @Size(max = 255, message = "Formation name cannot exceed 255 characters")
    private String name;

    // requires a valid matching strategy
    @NotNull(message = "Matching strategy is required")
    private FormationStrategy strategy;

    // requires at least one valid student id
    @NotEmpty(message = "At least one student must be selected")
    private List<
            @NotNull(message = "Student ID cannot be null")
            @Positive(message = "Student ID must be positive")
            Long> studentIds;

    // Optional on the API for backward compatibility; required by the new wizard.
    @Positive(message = "Course unit ID must be positive")
    private Long courseUnitId;

    public Long getCourseUnitId() { return courseUnitId; }
    public void setCourseUnitId(Long courseUnitId) { this.courseUnitId = courseUnitId; }

    public CreateFormationRequest() {
    }

    public CreateFormationRequest(
            String name,
            FormationStrategy strategy,
            List<Long> studentIds) {
        this.name = name;
        this.strategy = strategy;
        this.studentIds = studentIds;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public FormationStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(FormationStrategy strategy) {
        this.strategy = strategy;
    }

    public List<Long> getStudentIds() {
        return studentIds;
    }

    public void setStudentIds(List<Long> studentIds) {
        this.studentIds = studentIds;
    }
}
