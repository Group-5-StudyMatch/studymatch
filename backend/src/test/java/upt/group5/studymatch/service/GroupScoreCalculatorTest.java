package upt.group5.studymatch.service;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import upt.group5.studymatch.model.StudentCompetencyVector;

import static org.junit.jupiter.api.Assertions.*;

class GroupScoreCalculatorTest {

    private static final double DELTA = 0.0001;

    @Test
    void shouldCalculateComplementaryScoreForMixedProfiles() {

        List<StudentCompetencyVector> group = List.of(
                createProfileA(1L),
                createProfileA(2L),
                createProfileB(3L),
                createProfileB(4L)
        );

        assertEquals(
                0.9,
                GroupScoreCalculator.calculateComplementaryScore(group),
                DELTA
        );
    }

    @Test
    void shouldCalculateComplementaryScoreForIdenticalProfiles() {

        List<StudentCompetencyVector> group = List.of(
                createProfileA(1L),
                createProfileA(2L),
                createProfileA(3L),
                createProfileA(4L)
        );

        assertEquals(
                0.6,
                GroupScoreCalculator.calculateComplementaryScore(group),
                DELTA
        );
    }

    @Test
    void shouldReturnMaximumComplementaryScore() {

        List<StudentCompetencyVector> group = List.of(
                createUniformVector(1L, 1.0),
                createUniformVector(2L, 0.0),
                createUniformVector(3L, 0.0),
                createUniformVector(4L, 0.0)
        );

        assertEquals(
                1.0,
                GroupScoreCalculator.calculateComplementaryScore(group),
                DELTA
        );
    }

    @Test
    void shouldReturnZeroComplementaryScore() {

        List<StudentCompetencyVector> group = List.of(
                createUniformVector(1L, 0.0),
                createUniformVector(2L, 0.0),
                createUniformVector(3L, 0.0),
                createUniformVector(4L, 0.0)
        );

        assertEquals(
                0.0,
                GroupScoreCalculator.calculateComplementaryScore(group),
                DELTA
        );
    }

    @Test
    void shouldCalculateDistanceBetweenDifferentProfiles() {

        StudentCompetencyVector first = createProfileA(1L);
        StudentCompetencyVector second = createProfileB(2L);

        assertEquals(
                0.6,
                GroupScoreCalculator.calculateDistance(first, second),
                DELTA
        );
    }

    @Test
    void shouldReturnZeroDistanceForIdenticalProfiles() {

        assertEquals(
                0.0,
                GroupScoreCalculator.calculateDistance(
                        createProfileA(1L),
                        createProfileA(2L)
                ),
                DELTA
        );
    }

    @Test
    void shouldCalculateDistanceSymmetrically() {

        StudentCompetencyVector first = createProfileA(1L);
        StudentCompetencyVector second = createProfileB(2L);

        assertEquals(
                GroupScoreCalculator.calculateDistance(first, second),
                GroupScoreCalculator.calculateDistance(second, first),
                DELTA
        );
    }

    @Test
    void shouldReturnMaximumDistance() {

        assertEquals(
                1.0,
                GroupScoreCalculator.calculateDistance(
                        createUniformVector(1L, 0.0),
                        createUniformVector(2L, 1.0)
                ),
                DELTA
        );
    }

    @Test
    void shouldCalculateSimilarScoreForMixedProfiles() {

        List<StudentCompetencyVector> group = List.of(
                createProfileA(1L),
                createProfileA(2L),
                createProfileB(3L),
                createProfileB(4L)
        );

        assertEquals(
                0.6,
                GroupScoreCalculator.calculateSimilarScore(group),
                DELTA
        );
    }

    @Test
    void shouldReturnMaximumSimilarScoreForIdenticalProfiles() {

        List<StudentCompetencyVector> group = List.of(
                createProfileA(1L),
                createProfileA(2L),
                createProfileA(3L),
                createProfileA(4L)
        );

        assertEquals(
                1.0,
                GroupScoreCalculator.calculateSimilarScore(group),
                DELTA
        );
    }

    @Test
    void shouldCalculateSimilarScoreForFiveStudents() {

        List<StudentCompetencyVector> group = List.of(
                createProfileA(1L),
                createProfileA(2L),
                createProfileA(3L),
                createProfileB(4L),
                createProfileB(5L)
        );

        assertEquals(
                0.64,
                GroupScoreCalculator.calculateSimilarScore(group),
                DELTA
        );
    }

    @Test
    void shouldReturnOneForSingleStudentSimilarity() {

        List<StudentCompetencyVector> group =
                List.of(createProfileA(1L));

        assertEquals(
                1.0,
                GroupScoreCalculator.calculateSimilarScore(group),
                DELTA
        );
    }

    @Test
    void shouldRejectEmptyGroups() {

        assertThrows(
                IllegalArgumentException.class,
                () -> GroupScoreCalculator
                        .calculateComplementaryScore(List.of())
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> GroupScoreCalculator
                        .calculateSimilarScore(List.of())
        );
    }

    @Test
    void shouldRejectNullGroups() {

        assertThrows(
                IllegalArgumentException.class,
                () -> GroupScoreCalculator
                        .calculateComplementaryScore(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> GroupScoreCalculator
                        .calculateSimilarScore(null)
        );
    }

    private StudentCompetencyVector createProfileA(Long id) {

        return new StudentCompetencyVector(
                id,
                List.of(
                        0.9, 0.9, 0.9, 0.9,
                        0.3, 0.3, 0.3, 0.3
                )
        );
    }

    private StudentCompetencyVector createProfileB(Long id) {

        return new StudentCompetencyVector(
                id,
                List.of(
                        0.3, 0.3, 0.3, 0.3,
                        0.9, 0.9, 0.9, 0.9
                )
        );
    }

    private StudentCompetencyVector createUniformVector(
            Long id,
            double score) {

        return new StudentCompetencyVector(
                id,
                Collections.nCopies(8, score)
        );
    }
}
