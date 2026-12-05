package upt.group5.studymatch.dto;

public class DevelopmentGoalRequestDTO {

    private Long skillId;
    private Integer targetLevel;

    public DevelopmentGoalRequestDTO() {
    }

    public Long getSkillId() {
        return skillId;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
    }

    public Integer getTargetLevel() {
        return targetLevel;
    }

    public void setTargetLevel(Integer targetLevel) {
        this.targetLevel = targetLevel;
    }
}
