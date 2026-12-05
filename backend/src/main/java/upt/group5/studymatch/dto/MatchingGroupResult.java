package upt.group5.studymatch.dto;

import java.util.List;

public class MatchingGroupResult {

    private final int groupNumber;
    private final List<Long> studentIds;
    private final double score;
    private final GroupExplanation explanation;

    public MatchingGroupResult(
            int groupNumber,
            List<Long> studentIds,
            double score) {
        this(groupNumber, studentIds, score, null);
    }

    public MatchingGroupResult(int groupNumber, List<Long> studentIds,
                               double score, GroupExplanation explanation) {

        this.groupNumber = groupNumber;

        // prevent changes to the group members
        this.studentIds = List.copyOf(studentIds);

        this.score = score;
        this.explanation = explanation;
    }

    public int getGroupNumber() {
        return groupNumber;
    }

    public List<Long> getStudentIds() {
        return studentIds;
    }

    public GroupExplanation getExplanation() {
        return explanation;
    }

    public double getScore() {
        return score;
    }
}
