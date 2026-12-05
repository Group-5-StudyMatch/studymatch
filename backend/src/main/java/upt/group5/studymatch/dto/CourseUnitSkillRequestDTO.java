package upt.group5.studymatch.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;

public class CourseUnitSkillRequestDTO {

    @NotNull
    @Positive
    private Long skillId;
    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("1.0")
    private Double weight;

    public CourseUnitSkillRequestDTO() {
    }

    public Long getSkillId() {
        return skillId;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }
}

