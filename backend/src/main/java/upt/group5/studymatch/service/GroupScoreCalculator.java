package upt.group5.studymatch.service;

import java.util.List;

import upt.group5.studymatch.model.StudentCompetencyVector;

public class GroupScoreCalculator {

    private static final int COMPETENCY_COUNT = 8;

    public static double calculateComplementaryScore(
            List<StudentCompetencyVector> members) {

        if (members == null || members.isEmpty()) {
            throw new IllegalArgumentException(
                    "Group must contain at least one student"
            );
        }

        double total = 0.0;

        // find the highest score for each competency
        for (int k = 0; k < COMPETENCY_COUNT; k++) {

            double maxScore = 0.0;

            for (StudentCompetencyVector member : members) {

                maxScore = Math.max(
                        maxScore,
                        member.getScore(k)
                );
            }

            total += maxScore;
        }

        // calculate the average competency coverage
        return total / COMPETENCY_COUNT;
    }

    public static double calculateDistance(
            StudentCompetencyVector first,
            StudentCompetencyVector second) {

        double total = 0.0;

        // calculate the absolute difference for each competency
        for (int k = 0; k < COMPETENCY_COUNT; k++) {

            total += Math.abs(
                    first.getScore(k) - second.getScore(k)
            );
        }

        return total / COMPETENCY_COUNT;
    }

    public static double calculateSimilarScore(
            List<StudentCompetencyVector> members) {

        if (members == null || members.isEmpty()) {
            throw new IllegalArgumentException(
                    "Group must contain at least one student"
            );
        }

        // a single student has no differences to compare
        if (members.size() == 1) {
            return 1.0;
        }

        double totalDistance = 0.0;
        int pairCount = 0;

        // compare every unique pair of students
        for (int i = 0; i < members.size(); i++) {

            for (int j = i + 1; j < members.size(); j++) {

                totalDistance += calculateDistance(
                        members.get(i),
                        members.get(j)
                );

                pairCount++;
            }
        }

        // convert the average distance into a similarity score
        return 1.0 - (totalDistance / pairCount);
    }
}
