package upt.group5.studymatch.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.IntStream;
import java.util.List;

public class StudentCompetencyVector {

    private static final int COMPETENCY_COUNT = 8;

    private final Long studentId;
    private final List<Double> scores;
    private final List<Double> documentedScores;
    private final List<SkillIdentity> skills;

    public record SkillIdentity(Long id, String name) {}

    public StudentCompetencyVector(Long studentId, List<Double> scores) {
        this(studentId, scores, IntStream.rangeClosed(1, COMPETENCY_COUNT)
                .mapToObj(index -> new SkillIdentity(null, "C" + index))
                .toList());
    }

    public StudentCompetencyVector(Long studentId, List<Double> scores,
                                   List<SkillIdentity> skills) {

        if (studentId == null || studentId <= 0) {
            throw new IllegalArgumentException("Invalid student ID");
        }

        if (scores == null || scores.size() != COMPETENCY_COUNT) {
            throw new IllegalArgumentException(
                    "A student must have exactly eight competencies"
            );
        }

        if (skills == null || skills.size() != COMPETENCY_COUNT) {
            throw new IllegalArgumentException("Eight skill identities are required");
        }

        this.studentId = studentId;
        this.skills = List.copyOf(skills);
        // Unlike the matching vector, this snapshot preserves unknown scores.
        this.documentedScores = Collections.unmodifiableList(new ArrayList<>(scores));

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

    public Double getDocumentedScore(int index) {
        return documentedScores.get(index);
    }

    public SkillIdentity getSkill(int index) {
        return skills.get(index);
    }

    public double getScore(int index) {
        return scores.get(index);
    }
}
