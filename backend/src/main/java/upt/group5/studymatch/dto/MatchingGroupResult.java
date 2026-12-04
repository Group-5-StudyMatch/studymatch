package upt.group5.studymatch.dto;

import java.util.List;

public class MatchingGroupResult {

    private final int groupNumber;
    private final List<Long> studentIds;
    private final double score;

    public MatchingGroupResult(
            int groupNumber,
            List<Long> studentIds,
            double score) {

        this.groupNumber = groupNumber;

        // prevent changes to the group members
        this.studentIds = List.copyOf(studentIds);

        this.score = score;
    }

    public int getGroupNumber() {
        return groupNumber;
    }

    public List<Long> getStudentIds() {
        return studentIds;
    }

    public double getScore() {
        return score;
    }
}
