package upt.group5.studymatch.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class StudentCompetencyVectorTest {

    @Test
    void shouldCreateVectorWithEightCompetencies() {

        List<Double> scores = List.of(
                0.8, 0.5, 0.6, 0.3,
                0.9, 0.4, 0.2, 0.7
        );

        StudentCompetencyVector vector =
                new StudentCompetencyVector(1L, scores);

        assertEquals(1L, vector.getStudentId());
        assertEquals(8, vector.getScores().size());
        assertEquals(scores, vector.getScores());
        assertEquals(0.8, vector.getScore(0), 0.0001);
    }

    @Test
    void shouldReplaceMissingScoresWithZero() {

        List<Double> scores = Arrays.asList(
                0.8, null, 0.6, null,
                0.9, 0.4, null, 0.7
        );

        StudentCompetencyVector vector =
                new StudentCompetencyVector(1L, scores);

        assertEquals(
                List.of(
                        0.8, 0.0, 0.6, 0.0,
                        0.9, 0.4, 0.0, 0.7
                ),
                vector.getScores()
        );

        // verify that the original scores remain unchanged
        assertNull(scores.get(1));
        assertNull(scores.get(3));
        assertNull(scores.get(6));
    }

    @Test
    void shouldAcceptBoundaryScores() {

        StudentCompetencyVector vector =
                new StudentCompetencyVector(
                        1L,
                        List.of(
                                0.0, 1.0, 0.0, 1.0,
                                0.0, 1.0, 0.0, 1.0
                        )
                );

        assertEquals(0.0, vector.getScore(0), 0.0001);
        assertEquals(1.0, vector.getScore(1), 0.0001);
    }

    @Test
    void shouldRejectInvalidNumberOfCompetencies() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new StudentCompetencyVector(
                        1L,
                        List.of(
                                0.5, 0.5, 0.5, 0.5,
                                0.5, 0.5, 0.5
                        )
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new StudentCompetencyVector(
                        1L,
                        List.of(
                                0.5, 0.5, 0.5, 0.5,
                                0.5, 0.5, 0.5, 0.5, 0.5
                        )
                )
        );
    }

    @Test
    void shouldRejectScoresOutsideValidRange() {

        for (double invalidScore : new double[]{
                -0.1,
                1.1,
                Double.NaN,
                Double.POSITIVE_INFINITY,
                Double.NEGATIVE_INFINITY
        }) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> new StudentCompetencyVector(
                            1L,
                            List.of(
                                    invalidScore, 0.5, 0.5, 0.5,
                                    0.5, 0.5, 0.5, 0.5
                            )
                    )
            );
        }
    }

    @Test
    void shouldRejectInvalidStudentIds() {

        List<Double> scores = List.of(
                0.5, 0.5, 0.5, 0.5,
                0.5, 0.5, 0.5, 0.5
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new StudentCompetencyVector(null, scores)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new StudentCompetencyVector(0L, scores)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new StudentCompetencyVector(-1L, scores)
        );
    }

    @Test
    void shouldRejectNullCompetencyList() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new StudentCompetencyVector(1L, null)
        );
    }

    @Test
    void shouldPreventChangesToVector() {

        List<Double> scores = new ArrayList<>(
                List.of(
                        0.8, 0.5, 0.6, 0.3,
                        0.9, 0.4, 0.2, 0.7
                )
        );

        StudentCompetencyVector vector =
                new StudentCompetencyVector(1L, scores);

        // changing the original list must not affect the vector
        scores.set(0, 0.1);

        assertEquals(0.8, vector.getScore(0), 0.0001);

        // the returned list must also be immutable
        assertThrows(
                UnsupportedOperationException.class,
                () -> vector.getScores().set(0, 0.2)
        );
    }
}
