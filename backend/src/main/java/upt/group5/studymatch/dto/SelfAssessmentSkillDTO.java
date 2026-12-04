package upt.group5.studymatch.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

public class SelfAssessmentSkillDTO {

    @NotNull
    @Positive
    private Long skillId;
    @NotNull
    @Min(0)
    @Max(3)
    private Integer level;
    public SelfAssessmentSkillDTO() {
    }

    public SelfAssessmentSkillDTO(Long skillId, Integer level) {
        this.skillId = skillId;
        this.level = level;
    }

    public Long getSkillId() {
        return skillId;
    }

    public Integer getLevel() {
        return level;
    }
}
