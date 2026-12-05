package upt.group5.studymatch.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class OnboardingRequestDTO {

    @NotNull
    @Size(min = 8, max = 8)
    private List<@NotNull @Valid SelfAssessmentSkillDTO> skills;

    public OnboardingRequestDTO() {
    }

    public OnboardingRequestDTO(
            List<SelfAssessmentSkillDTO> skills) {

        this.skills = skills;
    }

    public List<SelfAssessmentSkillDTO> getSkills() {
        return skills;
    }

    public void setSkills(List<SelfAssessmentSkillDTO> skills) {
        this.skills = skills;
    }
}
