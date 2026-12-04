package upt.group5.studymatch.model;

import java.util.ArrayList;
import java.util.List;

public class StudentCompetencyVector {

    private static final int COMPETENCY_COUNT = 8;

    private final Long studentId;
    private final List<Double> scores;

    public StudentCompetencyVector(Long studentId, List<Double> scores) {

        if (studentId == null || studentId <= 0) {
            throw new IllegalArgumentException("Invalid student ID");
        }

        if (scores == null || scores.size() != COMPETENCY_COUNT) {
            throw new IllegalArgumentException(
                    "A student must have exactly eight competencies"
            );
        }

        this.studentId = studentId;

        List<Double> normalizedScores = new ArrayList<>();

        for (Double score : scores) {

            // temporarily replace missing scores with zero for matching
            if (score == null) {
                normalizedScores.add(0.0);
            } else {

                if (!Double.isFinite(score) || score < 0 || score > 1) {
                    throw new IllegalArgumentException(
                            "Competency scores must be between 0 and 1"
                    );
                }

                normalizedScores.add(score);
            }
        }

        // prevent changes to the competency vector
        this.scores = List.copyOf(normalizedScores);
    }

    public Long getStudentId() {
        return studentId;
    }

    public List<Double> getScores() {
        return scores;
    }

    public double getScore(int index) {
        return scores.get(index);
    }
}
