package upt.group5.studymatch.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.LongStream;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import upt.group5.studymatch.model.FormationStrategy;
import upt.group5.studymatch.model.StudentCompetencyVector;

/** Regression checks against the matching objective, using independent score calculations. */
class MatchingRegressionTest {

    private static final double DELTA = 1e-9;

    @Test
    void complementaryFormationShouldHaveNoImprovingSingleSwap() {
        verifyHeterogeneousCohorts(FormationStrategy.COMPLEMENTARY);
    }

    @Test
    void similarFormationShouldHaveNoImprovingSingleSwap() {
        verifyHeterogeneousCohorts(FormationStrategy.SIMILAR);
    }

    @Test
    void shouldCalculateScoresForAsymmetricCompetencies() {
        var members = List.of(
                new StudentCompetencyVector(1L, List.of(1.0, 0.0, 0.5, 0.0, 1.0, 0.0, 0.0, 0.0)),
                new StudentCompetencyVector(2L, List.of(0.0, 1.0, 0.5, 0.0, 0.0, 0.0, 0.0, 0.0)),
                new StudentCompetencyVector(3L, List.of(0.0, 0.0, 0.5, 1.0, 0.0, 0.5, 0.0, 0.0)),
                new StudentCompetencyVector(4L, List.of(0.0, 0.0, 0.5, 0.0, 0.0, 0.0, 0.5, 0.0)));

        // Per-axis maxima: 1, 1, .5, 1, 1, .5, .5, 0.
        assertEquals(5.5 / 8, GroupScoreCalculator.calculateComplementaryScore(members), DELTA);
        // Sum of absolute differences over all six pairs: 15.
        assertEquals(1 - 15.0 / (6 * 8), GroupScoreCalculator.calculateSimilarScore(members), DELTA);
    }

    @Test
    void unknownScoresShouldNotChangeMatchingComparedWithExplicitZero() {
        var unknown = new ArrayList<>(cohort(9, 17));
        var zero = new ArrayList<>(unknown);
        unknown.set(0, new StudentCompetencyVector(1L,
                Arrays.asList(null, 0.8, 0.0, 0.3, null, 0.6, 0.4, 0.2)));
        zero.set(0, new StudentCompetencyVector(1L,
                List.of(0.0, 0.8, 0.0, 0.3, 0.0, 0.6, 0.4, 0.2)));

        for (var strategy : FormationStrategy.values()) {
            var unknownGroups = MatchingAlgorithm.generateGroups(unknown, strategy);
            var zeroGroups = MatchingAlgorithm.generateGroups(zero, strategy);
            assertEquals(ids(zeroGroups), ids(unknownGroups), strategy.name());
            assertEquals(formationScore(zeroGroups, strategy),
                    formationScore(unknownGroups, strategy), DELTA);
        }
    }

    @Test
    void returnedFormationShouldBeImmutable() {
        for (var strategy : FormationStrategy.values()) {
            var groups = MatchingAlgorithm.generateGroups(cohort(9, 17), strategy);
            assertThrows(UnsupportedOperationException.class, () -> groups.clear());
            assertThrows(UnsupportedOperationException.class, () -> groups.get(0).clear());
        }
    }

    private void verifyHeterogeneousCohorts(FormationStrategy strategy) {
        // Fixed seeds keep tests reproducible. Different cohort sizes exercise unequal groups.
        for (int size : List.of(9, 13, 23)) {
            for (long seed : List.of(17L, 42L, 2026L)) {
                var students = cohort(size, seed);
                var groups = MatchingAlgorithm.generateGroups(students, strategy);
                String context = strategy + ", size=" + size + ", seed=" + seed;

                assertEquals(LongStream.rangeClosed(1, size).boxed().toList(),
                        groups.stream().flatMap(List::stream)
                                .map(StudentCompetencyVector::getStudentId).sorted().toList(), context);
                assertEquals((size + 4) / 5, groups.size(), context);
                assertTrue(groups.stream().allMatch(g -> g.size() >= 4 && g.size() <= 5), context);
                int minimum = groups.stream().mapToInt(List::size).min().orElseThrow();
                int maximum = groups.stream().mapToInt(List::size).max().orElseThrow();
                assertTrue(maximum - minimum <= 1, context);

                // Compare both production formulas to independent reference implementations.
                for (var group : groups) {
                    assertEquals(referenceScore(group, FormationStrategy.COMPLEMENTARY),
                            GroupScoreCalculator.calculateComplementaryScore(group), DELTA, context);
                    assertEquals(referenceScore(group, FormationStrategy.SIMILAR),
                            GroupScoreCalculator.calculateSimilarScore(group), DELTA, context);
                }

                double current = formationScore(groups, strategy);
                assertTrue(current >= 0 && current <= 1 + DELTA, context);
                var shuffled = new ArrayList<>(students);
                Collections.shuffle(shuffled, new Random(seed + 1));
                assertEquals(ids(groups), ids(MatchingAlgorithm.generateGroups(shuffled, strategy)), context);

                // Independently enumerate every possible cross-group swap.
                // This checks a local optimum, not an unsupported claim of global optimality.
                for (int i = 0; i < groups.size(); i++) {
                    for (int j = i + 1; j < groups.size(); j++) {
                        var first = groups.get(i);
                        var second = groups.get(j);
                        double before = referenceScore(first, strategy) + referenceScore(second, strategy);
                        for (int a = 0; a < first.size(); a++) {
                            for (int b = 0; b < second.size(); b++) {
                                var swappedFirst = new ArrayList<>(first);
                                var swappedSecond = new ArrayList<>(second);
                                swappedFirst.set(a, second.get(b));
                                swappedSecond.set(b, first.get(a));
                                double after = referenceScore(swappedFirst, strategy)
                                        + referenceScore(swappedSecond, strategy);
                                assertTrue(after <= before + DELTA,
                                        context + ": improving swap between " + first.get(a).getStudentId()
                                                + " and " + second.get(b).getStudentId());
                            }
                        }
                    }
                }
            }
        }
    }

    private List<StudentCompetencyVector> cohort(int size, long seed) {
        Random random = new Random(seed);
        var students = new ArrayList<StudentCompetencyVector>();
        for (long id = 1; id <= size; id++) {
            var scores = new ArrayList<Double>();
            for (int k = 0; k < 8; k++) {
                scores.add(random.nextInt(11) / 10.0);
            }
            students.add(new StudentCompetencyVector(id, scores));
        }
        return students;
    }

    private List<List<Long>> ids(List<List<StudentCompetencyVector>> groups) {
        return groups.stream().map(group -> group.stream()
                .map(StudentCompetencyVector::getStudentId).toList()).toList();
    }

    private double formationScore(List<List<StudentCompetencyVector>> groups, FormationStrategy strategy) {
        return groups.stream().mapToDouble(group -> referenceScore(group, strategy)).average().orElseThrow();
    }

    private double referenceScore(List<StudentCompetencyVector> group, FormationStrategy strategy) {
        if (strategy == FormationStrategy.COMPLEMENTARY) {
            double sum = 0;
            for (int k = 0; k < 8; k++) {
                final int axis = k;
                sum += group.stream().mapToDouble(s -> s.getScores().get(axis)).max().orElseThrow();
            }
            return sum / 8;
        }
        if (group.size() == 1) return 1;
        double differences = 0;
        for (int i = 0; i < group.size(); i++) {
            for (int j = i + 1; j < group.size(); j++) {
                for (int k = 0; k < 8; k++) {
                    differences += Math.abs(group.get(i).getScores().get(k) - group.get(j).getScores().get(k));
                }
            }
        }
        int pairs = group.size() * (group.size() - 1) / 2;
        return 1 - differences / (8 * pairs);
    }
}
