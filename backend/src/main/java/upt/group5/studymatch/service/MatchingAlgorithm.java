package upt.group5.studymatch.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import upt.group5.studymatch.model.FormationStrategy;
import upt.group5.studymatch.model.StudentCompetencyVector;

public class MatchingAlgorithm {

    private static final double EPSILON = 0.000000001;

    public static List<List<StudentCompetencyVector>> generateGroups(
            List<StudentCompetencyVector> students,
            FormationStrategy strategy) {

        if (students == null || strategy == null) {
            throw new IllegalArgumentException(
                    "Students and strategy are required"
            );
        }

        // validate student identifiers
        Set<Long> studentIds = new HashSet<>();

        for (StudentCompetencyVector student : students) {

            if (student == null ||
                    !studentIds.add(student.getStudentId())) {

                throw new IllegalArgumentException(
                        "Students must be valid and unique"
                );
            }
        }

        // determine the required group sizes
        List<Integer> groupSizes =
                GroupSizeDistributor.distribute(students.size());

        // sort students to ensure deterministic results
        List<StudentCompetencyVector> remaining =
                new ArrayList<>(students);

        remaining.sort(
                Comparator.comparing(
                        StudentCompetencyVector::getStudentId
                )
        );

        List<List<StudentCompetencyVector>> groups =
                new ArrayList<>();

        // construct the initial groups
        for (Integer groupSize : groupSizes) {

            List<StudentCompetencyVector> group =
                    new ArrayList<>();

            group.add(remaining.remove(0));

            while (group.size() < groupSize) {

                StudentCompetencyVector bestStudent =
                        findBestStudent(group, remaining, strategy);

                group.add(bestStudent);
                remaining.remove(bestStudent);
            }

            groups.add(group);
        }

        // improve the initial formation through student swaps
        improveGroups(groups, strategy);

        sortGroups(groups);

        return groups.stream()
                .map(List::copyOf)
                .toList();
    }

    private static StudentCompetencyVector findBestStudent(
            List<StudentCompetencyVector> group,
            List<StudentCompetencyVector> remaining,
            FormationStrategy strategy) {

        StudentCompetencyVector bestStudent = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (StudentCompetencyVector candidate : remaining) {

            List<StudentCompetencyVector> temporaryGroup =
                    new ArrayList<>(group);

            temporaryGroup.add(candidate);

            double score = calculateScore(
                    temporaryGroup,
                    strategy
            );

            if (bestStudent == null ||
                    score > bestScore + EPSILON ||
                    (Math.abs(score - bestScore) <= EPSILON &&
                    candidate.getStudentId()
                            < bestStudent.getStudentId())) {

                bestStudent = candidate;
                bestScore = score;
            }
        }

        return bestStudent;
    }

    private static void improveGroups(
            List<List<StudentCompetencyVector>> groups,
            FormationStrategy strategy) {

        boolean improved;

        do {

            improved = false;

            search:
            for (int i = 0; i < groups.size(); i++) {

                for (int j = i + 1; j < groups.size(); j++) {

                    List<StudentCompetencyVector> first =
                            groups.get(i);

                    List<StudentCompetencyVector> second =
                            groups.get(j);

                    double currentScore =
                            calculateScore(first, strategy) +
                            calculateScore(second, strategy);

                    List<Long> currentSequence =
                            getCanonicalSequence(groups);

                    for (int a = 0; a < first.size(); a++) {

                        for (int b = 0; b < second.size(); b++) {

                            StudentCompetencyVector firstStudent =
                                    first.get(a);

                            StudentCompetencyVector secondStudent =
                                    second.get(b);

                            // temporarily swap the students
                            first.set(a, secondStudent);
                            second.set(b, firstStudent);

                            double newScore =
                                    calculateScore(first, strategy) +
                                    calculateScore(second, strategy);

                            boolean betterScore =
                                    newScore > currentScore + EPSILON;

                            boolean equalScore =
                                    Math.abs(newScore - currentScore)
                                            <= EPSILON;

                            boolean betterTie = equalScore &&
                                    compareSequences(
                                            getCanonicalSequence(groups),
                                            currentSequence
                                    ) < 0;

                            if (betterScore || betterTie) {

                                improved = true;
                                break search;
                            }

                            // restore the original students
                            first.set(a, firstStudent);
                            second.set(b, secondStudent);
                        }
                    }
                }
            }

        } while (improved);
    }

    private static double calculateScore(
            List<StudentCompetencyVector> group,
            FormationStrategy strategy) {

        return switch (strategy) {

            case COMPLEMENTARY ->
                    GroupScoreCalculator
                            .calculateComplementaryScore(group);

            case SIMILAR ->
                    GroupScoreCalculator
                            .calculateSimilarScore(group);
        };
    }

    private static void sortGroups(
            List<List<StudentCompetencyVector>> groups) {

        // sort students within each group
        for (List<StudentCompetencyVector> group : groups) {

            group.sort(
                    Comparator.comparing(
                            StudentCompetencyVector::getStudentId
                    )
            );
        }

        // sort groups by their lowest student identifier
        groups.sort(
                Comparator.comparing(
                        group -> group.get(0).getStudentId()
                )
        );
    }

    private static List<Long> getCanonicalSequence(
            List<List<StudentCompetencyVector>> groups) {

        List<List<StudentCompetencyVector>> copy =
                new ArrayList<>();

        for (List<StudentCompetencyVector> group : groups) {
            copy.add(new ArrayList<>(group));
        }

        sortGroups(copy);

        List<Long> sequence = new ArrayList<>();

        for (List<StudentCompetencyVector> group : copy) {

            for (StudentCompetencyVector student : group) {
                sequence.add(student.getStudentId());
            }
        }

        return sequence;
    }

    private static int compareSequences(
            List<Long> first,
            List<Long> second) {

        for (int i = 0; i < first.size(); i++) {

            int comparison = Long.compare(
                    first.get(i),
                    second.get(i)
            );

            if (comparison != 0) {
                return comparison;
            }
        }

        return 0;
    }
}
