package upt.group5.studymatch.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import upt.group5.studymatch.exception.InvalidGroupConfigurationException;
import upt.group5.studymatch.model.FormationStrategy;
import upt.group5.studymatch.model.StudentCompetencyVector;

class MatchingAlgorithmTest {

    // tolerance used when comparing floating-point scores
    private static final double DELTA = 0.0001;

    // verify that complementary matching maximizes skill coverage in the example
    @Test
    void shouldGenerateComplementaryGroups() {

        List<List<StudentCompetencyVector>> groups =
                MatchingAlgorithm.generateGroups(
                        createMixedProfiles(),
                        FormationStrategy.COMPLEMENTARY
                );

        assertEquals(2, groups.size());

        for (List<StudentCompetencyVector> group : groups) {

            assertEquals(4, group.size());

            assertEquals(
                    0.9,
                    GroupScoreCalculator.calculateComplementaryScore(group),
                    DELTA
            );
        }
    }

    // verify that similar matching groups students with identical profiles
    @Test
    void shouldGenerateSimilarGroups() {

        List<List<StudentCompetencyVector>> groups =
                MatchingAlgorithm.generateGroups(
                        createMixedProfiles(),
                        FormationStrategy.SIMILAR
                );

        assertEquals(
                List.of(
                        List.of(1L, 2L, 3L, 4L),
                        List.of(5L, 6L, 7L, 8L)
                ),
                extractGroupIds(groups)
        );

        for (List<StudentCompetencyVector> group : groups) {

            assertEquals(
                    1.0,
                    GroupScoreCalculator.calculateSimilarScore(group),
                    DELTA
            );
        }
    }

    // verify that every student is assigned exactly once
    @Test
    void shouldAssignEveryStudentExactlyOnce() {

        List<StudentCompetencyVector> students =
                createUniformStudents(23);

        List<Long> expectedIds = students.stream()
                .map(StudentCompetencyVector::getStudentId)
                .sorted()
                .toList();

        for (FormationStrategy strategy : FormationStrategy.values()) {

            List<List<StudentCompetencyVector>> groups =
                    MatchingAlgorithm.generateGroups(students, strategy);

            // collect all assigned student identifiers
            List<Long> assignedIds = groups.stream()
                    .flatMap(List::stream)
                    .map(StudentCompetencyVector::getStudentId)
                    .sorted()
                    .toList();

            assertEquals(expectedIds, assignedIds);
        }
    }

    // verify that group sizes follow the group size distributor
    @Test
    void shouldRespectGroupSizeDistribution() {

        for (FormationStrategy strategy : FormationStrategy.values()) {

            List<List<StudentCompetencyVector>> groups =
                    MatchingAlgorithm.generateGroups(
                            createUniformStudents(23),
                            strategy
                    );

            List<Integer> sizes = groups.stream()
                    .map(List::size)
                    .sorted(Collections.reverseOrder())
                    .toList();

            assertEquals(List.of(5, 5, 5, 4, 4), sizes);

            // verify that every group contains four or five students
            for (List<StudentCompetencyVector> group : groups) {

                assertTrue(group.size() >= 4);
                assertTrue(group.size() <= 5);
            }
        }
    }

    // verify that four students form a single group
    @Test
    void shouldGenerateSingleGroupWithFourStudents() {

        for (FormationStrategy strategy : FormationStrategy.values()) {

            List<List<StudentCompetencyVector>> groups =
                    MatchingAlgorithm.generateGroups(
                            createUniformStudents(4),
                            strategy
                    );

            assertEquals(1, groups.size());
            assertEquals(4, groups.get(0).size());
        }
    }

    // verify that five students form a single group
    @Test
    void shouldGenerateSingleGroupWithFiveStudents() {

        for (FormationStrategy strategy : FormationStrategy.values()) {

            List<List<StudentCompetencyVector>> groups =
                    MatchingAlgorithm.generateGroups(
                            createUniformStudents(5),
                            strategy
                    );

            assertEquals(1, groups.size());
            assertEquals(5, groups.get(0).size());
        }
    }

    // verify that invalid student totals are rejected
    @Test
    void shouldRejectInvalidStudentTotals() {

        List<Integer> invalidTotals =
                List.of(0, 1, 2, 3, 6, 7, 11);

        for (FormationStrategy strategy : FormationStrategy.values()) {

            for (Integer total : invalidTotals) {

                assertThrows(
                        InvalidGroupConfigurationException.class,
                        () -> MatchingAlgorithm.generateGroups(
                                createUniformStudents(total),
                                strategy
                        )
                );
            }
        }
    }

    // verify that duplicate student identifiers are rejected
    @Test
    void shouldRejectDuplicateStudents() {

        List<StudentCompetencyVector> students =
                createUniformStudents(4);

        // replace the last student with an existing student
        students.set(3, students.get(0));

        assertThrows(
                IllegalArgumentException.class,
                () -> MatchingAlgorithm.generateGroups(
                        students,
                        FormationStrategy.COMPLEMENTARY
                )
        );
    }

    // verify that null student entries are rejected
    @Test
    void shouldRejectNullStudent() {

        List<StudentCompetencyVector> students =
                createUniformStudents(4);

        students.set(3, null);

        assertThrows(
                IllegalArgumentException.class,
                () -> MatchingAlgorithm.generateGroups(
                        students,
                        FormationStrategy.COMPLEMENTARY
                )
        );
    }

    // verify that a null student list is rejected
    @Test
    void shouldRejectNullStudentList() {

        assertThrows(
                IllegalArgumentException.class,
                () -> MatchingAlgorithm.generateGroups(
                        null,
                        FormationStrategy.COMPLEMENTARY
                )
        );
    }

    // verify that a matching strategy must be provided
    @Test
    void shouldRejectNullStrategy() {

        assertThrows(
                IllegalArgumentException.class,
                () -> MatchingAlgorithm.generateGroups(
                        createUniformStudents(4),
                        null
                )
        );
    }

    // verify that repeated executions produce identical results
    @Test
    void shouldProduceDeterministicResults() {

        List<StudentCompetencyVector> students =
                createMixedProfiles();

        for (FormationStrategy strategy : FormationStrategy.values()) {

            List<List<Long>> expected = extractGroupIds(
                    MatchingAlgorithm.generateGroups(students, strategy)
            );

            // repeat matching ten times with the same input
            for (int i = 0; i < 10; i++) {

                List<List<Long>> actual = extractGroupIds(
                        MatchingAlgorithm.generateGroups(students, strategy)
                );

                assertEquals(expected, actual);
            }
        }
    }

    // verify that input order does not affect the generated groups
    @Test
    void shouldProduceSameResultsWithShuffledInput() {

        List<StudentCompetencyVector> students =
                createMixedProfiles();

        List<StudentCompetencyVector> shuffledStudents =
                new ArrayList<>(students);

        // use a fixed seed to make the test reproducible
        Collections.shuffle(shuffledStudents, new Random(42));

        for (FormationStrategy strategy : FormationStrategy.values()) {

            List<List<Long>> expected = extractGroupIds(
                    MatchingAlgorithm.generateGroups(students, strategy)
            );

            List<List<Long>> actual = extractGroupIds(
                    MatchingAlgorithm.generateGroups(
                            shuffledStudents,
                            strategy
                    )
            );

            assertEquals(expected, actual);
        }
    }

    // verify that equal scores are resolved using student identifiers
    @Test
    void shouldUseLowestStudentIdsWhenScoresAreEqual() {

        List<StudentCompetencyVector> students =
                createUniformStudents(8);

        List<List<Long>> expected = List.of(
                List.of(1L, 2L, 3L, 4L),
                List.of(5L, 6L, 7L, 8L)
        );

        for (FormationStrategy strategy : FormationStrategy.values()) {

            List<List<Long>> actual = extractGroupIds(
                    MatchingAlgorithm.generateGroups(students, strategy)
            );

            assertEquals(expected, actual);
        }
    }

    // verify lexicographic tie-breaking in the complementary example
    @Test
    void shouldResolveComplementaryTiesLexicographically() {

        List<List<StudentCompetencyVector>> groups =
                MatchingAlgorithm.generateGroups(
                        createMixedProfiles(),
                        FormationStrategy.COMPLEMENTARY
                );

        assertEquals(
                List.of(
                        List.of(1L, 2L, 3L, 5L),
                        List.of(4L, 6L, 7L, 8L)
                ),
                extractGroupIds(groups)
        );
    }

    // verify that matching does not modify the original student list
    @Test
    void shouldNotModifyOriginalStudentList() {

        List<StudentCompetencyVector> students =
                createMixedProfiles();

        Collections.reverse(students);

        List<StudentCompetencyVector> original =
                new ArrayList<>(students);

        for (FormationStrategy strategy : FormationStrategy.values()) {

            MatchingAlgorithm.generateGroups(students, strategy);

            assertEquals(original, students);
        }
    }

    // create eight students with two complementary competency profiles
    private List<StudentCompetencyVector> createMixedProfiles() {

        List<StudentCompetencyVector> students =
                new ArrayList<>();

        for (long id = 1; id <= 8; id++) {

            List<Double> scores;

            if (id <= 4) {

                // first profile has higher scores in the first four competencies
                scores = List.of(
                        0.9, 0.9, 0.9, 0.9,
                        0.3, 0.3, 0.3, 0.3
                );

            } else {

                // second profile has higher scores in the last four competencies
                scores = List.of(
                        0.3, 0.3, 0.3, 0.3,
                        0.9, 0.9, 0.9, 0.9
                );
            }

            students.add(
                    new StudentCompetencyVector(id, scores)
            );
        }

        return students;
    }

    // create students with identical competency scores
    private List<StudentCompetencyVector> createUniformStudents(int total) {

        List<StudentCompetencyVector> students =
                new ArrayList<>();

        for (long id = 1; id <= total; id++) {

            students.add(
                    new StudentCompetencyVector(
                            id,
                            Collections.nCopies(8, 0.5)
                    )
            );
        }

        return students;
    }

    // extract student identifiers from each generated group
    private List<List<Long>> extractGroupIds(
            List<List<StudentCompetencyVector>> groups) {

        return groups.stream()
                .map(group -> group.stream()
                        .map(StudentCompetencyVector::getStudentId)
                        .toList())
                .toList();
    }
}
