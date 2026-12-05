package upt.group5.studymatch.dto;

import java.time.LocalDateTime;

public class DevelopmentGoalResponseDTO {

    private Long id;
    private Long skillId;
    private String skillName;
    private Integer targetLevel;
    private LocalDateTime createdAt;

    public DevelopmentGoalResponseDTO() {
    }

    public DevelopmentGoalResponseDTO(
            Long id,
            Long skillId,
            String skillName,
            Integer targetLevel,
            LocalDateTime createdAt) {

        this.id = id;
        this.skillId = skillId;
        this.skillName = skillName;
        this.targetLevel = targetLevel;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getSkillId() {
        return skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public Integer getTargetLevel() {
        return targetLevel;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
