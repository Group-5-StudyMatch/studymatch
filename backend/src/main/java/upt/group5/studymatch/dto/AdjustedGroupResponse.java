package upt.group5.studymatch.dto;

import java.math.BigDecimal;
import java.util.List;

// a group after a manual adjustment, with its recalculated score and explanation
public record AdjustedGroupResponse(
        Long id,
        Integer number,
        BigDecimal score,
        List<Long> studentIds,
        GroupExplanation explanation) {

    public AdjustedGroupResponse {
        studentIds = List.copyOf(studentIds);
    }
}