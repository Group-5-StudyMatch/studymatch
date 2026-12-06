package upt.group5.studymatch.dto;

import java.math.BigDecimal;
import java.util.List;

public class StudyGroupResponse {

    // identifies the group in the database
    private final Long id;

    // identifies the group within the formation
    private final Integer number;

    // stores the calculated matching score
    private final BigDecimal score;

    // stores the ids of the students assigned to the group
    private final List<Long> studentIds;
    private final GroupExplanation explanation;

    public StudyGroupResponse(
            Long id,
            Integer number,
            BigDecimal score,
            List<Long> studentIds) {
        this(id, number, score, studentIds, null);
    }

    public StudyGroupResponse(Long id, Integer number, BigDecimal score,
                              List<Long> studentIds, GroupExplanation explanation) {
        this.id = id;
        this.number = number;
        this.score = score;
        this.studentIds = List.copyOf(studentIds);
        this.explanation = explanation;
    }

    public GroupExplanation getExplanation() {
        return explanation;
    }

    public Long getId() {
        return id;
    }

    public Integer getNumber() {
        return number;
    }

    public BigDecimal getScore() {
        return score;
    }

    public List<Long> getStudentIds() {
        return studentIds;
    }
}
