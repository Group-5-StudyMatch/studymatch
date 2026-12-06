package upt.group5.studymatch.dto;

import java.util.List;

// the groups that were changed by a manual adjustment
public record GroupAdjustmentResponse(
        Long formationId,
        List<AdjustedGroupResponse> groups) {

    public GroupAdjustmentResponse {
        groups = List.copyOf(groups);
    }
}