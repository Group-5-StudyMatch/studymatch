package upt.group5.studymatch.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import upt.group5.studymatch.dto.GroupExplanation;
import upt.group5.studymatch.dto.MatchingGroupResult;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.dto.MatchingResult;
import upt.group5.studymatch.exception.InvalidGroupConfigurationException;
import upt.group5.studymatch.model.FormationStrategy;
import upt.group5.studymatch.model.StudentCompetencyVector;
import upt.group5.studymatch.repository.StudentRepository;

@Service
public class MatchingService {

    private final StudentRepository studentRepository;
    private final StudentEligibilityService eligibilityService;
    private final StudentCompetencyVectorService vectorService;

    public MatchingService(
            StudentRepository studentRepository,
            StudentEligibilityService eligibilityService,
            StudentCompetencyVectorService vectorService) {

        this.studentRepository = studentRepository;
        this.eligibilityService = eligibilityService;
        this.vectorService = vectorService;
    }

    @Transactional(readOnly = true)
    public MatchingResult generateFormation(
            List<Long> studentIds,
            FormationStrategy strategy) {

        // validate the selected students and strategy
        validateInput(studentIds, strategy);

        List<StudentCompetencyVector> eligibleStudents =
                new ArrayList<>();

        List<Long> excludedStudentIds =
                new ArrayList<>();

        List<Long> sortedStudentIds = studentIds.stream()
                .sorted()
                .toList();

        // verify eligibility and build competency vectors
        for (Long studentId : sortedStudentIds) {

            if (!studentRepository.existsById(studentId)) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found: " + studentId
                );
            }

            if (eligibilityService.isEligible(studentId)) {

                eligibleStudents.add(
                        vectorService.buildVector(studentId)
                );

            } else {

                excludedStudentIds.add(studentId);
            }
        }

        if (!compatibleCatalogues(eligibleStudents)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Students must share the same competency catalogue");
        }
        List<List<StudentCompetencyVector>> generatedGroups;

        try {
        generatedGroups = MatchingAlgorithm.generateGroups(
                eligibleStudents, strategy);
        } catch (InvalidGroupConfigurationException exception) {
        throw new InvalidGroupConfigurationException(
                exception.getNumberOfStudents(),
                excludedStudentIds);
        }

        List<MatchingGroupResult> groupResults =
                new ArrayList<>();

        int groupNumber = 1;

        // calculate the score and create the result for each group
        for (List<StudentCompetencyVector> group : generatedGroups) {

            List<Long> memberIds = group.stream()
                    .map(StudentCompetencyVector::getStudentId)
                    .toList();

            double score = switch (strategy) {

                case COMPLEMENTARY ->
                        GroupScoreCalculator
                                .calculateComplementaryScore(group);

                case SIMILAR ->
                        GroupScoreCalculator
                                .calculateSimilarScore(group);
            };

            groupResults.add(
                    new MatchingGroupResult(
                            groupNumber,
                            memberIds,
                            score,
                            GroupExplanationCalculator.explain(group, strategy)
                    )
            );

            groupNumber++;
        }

        // return the complete formation result
        return new MatchingResult(
                strategy,
                groupResults,
                excludedStudentIds
        );
    }

    // Use the same eligibility rule for the wizard and the generator.
    @Transactional(readOnly = true)
    public List<Long> getEligibleStudentIds() {
        return studentRepository.findAll().stream()
                .map(Student::getId)
                .filter(eligibilityService::isEligible)
                .sorted()
                .toList();
    }

    // Reconstruct explanations for saved membership without rerunning matching.
    @Transactional(readOnly = true)
    public GroupExplanation explainSavedGroup(List<Long> memberIds, FormationStrategy strategy) {
        try {
            var vectors = memberIds.stream().map(vectorService::buildVector).toList();
            if (!compatibleCatalogues(vectors)) return null;
            return GroupExplanationCalculator.explain(vectors, strategy);
        } catch (ResponseStatusException exception) {
            if (exception.getStatusCode().value() == 409) return null;
            throw exception;
        }
    }

    static boolean compatibleCatalogues(List<StudentCompetencyVector> vectors) {
        if (vectors.isEmpty()) return true;
        var first = vectors.get(0);
        for (var vector : vectors) {
            for (int i = 0; i < CourseSkillCatalog.SIZE; i++) {
                if (!java.util.Objects.equals(first.getSkill(i), vector.getSkill(i))) return false;
            }
        }
        return true;
    }

    private void validateInput(
            List<Long> studentIds,
            FormationStrategy strategy) {

        if (studentIds == null || studentIds.isEmpty()) {

            throw new IllegalArgumentException(
                    "At least one student must be selected"
            );
        }

        if (strategy == null) {

            throw new IllegalArgumentException(
                    "Matching strategy is required"
            );
        }

        Set<Long> uniqueIds = new HashSet<>();

        for (Long studentId : studentIds) {

            if (studentId == null || studentId <= 0) {

                throw new IllegalArgumentException(
                        "Invalid student ID"
                );
            }

            if (!uniqueIds.add(studentId)) {

                throw new IllegalArgumentException(
                        "Duplicate student ID: " + studentId
                );
            }
        }
    }
}
