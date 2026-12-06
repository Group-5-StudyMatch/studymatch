package upt.group5.studymatch.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.springframework.web.server.ResponseStatusException;

import upt.group5.studymatch.dto.MatchingGroupResult;
import upt.group5.studymatch.dto.MatchingResult;
import upt.group5.studymatch.exception.InvalidGroupConfigurationException;
import upt.group5.studymatch.model.FormationStrategy;
import upt.group5.studymatch.model.StudentCompetencyVector;
import upt.group5.studymatch.repository.StudentRepository;

class MatchingServiceTest {

    // tolerance used when comparing floating-point scores
    private static final double DELTA = 0.0001;

    private StudentRepository studentRepository;
    private StudentEligibilityService eligibilityService;
    private StudentCompetencyVectorService vectorService;

    private MatchingService service;

    // initialize the mocked dependencies before each test
    @BeforeEach
    void setUp() {

        studentRepository = mock(StudentRepository.class);

        eligibilityService =
                mock(StudentEligibilityService.class);

        vectorService =
                mock(StudentCompetencyVectorService.class);

        service = new MatchingService(
                studentRepository,
                eligibilityService,
                vectorService
        );
    }

    @Test
    void shouldExplainSavedMembersWithoutGeneratingNewGroups() {
        for (long id : List.of(1L, 2L, 3L, 4L)) {
            when(vectorService.buildVector(id)).thenReturn(new StudentCompetencyVector(
                    id, Collections.nCopies(8, 0.75)));
        }
        var explanation = service.explainSavedGroup(List.of(1L, 2L, 3L, 4L), FormationStrategy.COMPLEMENTARY);
        assertEquals(8, explanation.competencies().size());
        assertEquals(0.75, explanation.coverageScore(), DELTA);
        assertEquals(1.0, explanation.similarityScore(), DELTA);
        verifyNoInteractions(studentRepository, eligibilityService);
    }

    @Test
    void shouldReturnOnlyEligibleStudentIdsInOrder() {
        var first = mock(upt.group5.studymatch.model.Student.class);
        var second = mock(upt.group5.studymatch.model.Student.class);
        var third = mock(upt.group5.studymatch.model.Student.class);
        when(first.getId()).thenReturn(1L);
        when(second.getId()).thenReturn(2L);
        when(third.getId()).thenReturn(3L);
        when(studentRepository.findAll()).thenReturn(List.of(third, second, first));
        when(eligibilityService.isEligible(1L)).thenReturn(true);
        when(eligibilityService.isEligible(3L)).thenReturn(true);
        assertEquals(List.of(1L, 3L), service.getEligibleStudentIds());
        verifyNoInteractions(vectorService);
    }

    // verify that complementary matching generates groups with high skill coverage
    @Test
    void shouldGenerateComplementaryFormation() {

        List<Long> studentIds = prepareMixedStudents();

        MatchingResult result = service.generateFormation(
                studentIds,
                FormationStrategy.COMPLEMENTARY
        );

        // verify the selected strategy
        assertEquals(
                FormationStrategy.COMPLEMENTARY,
                result.getStrategy()
        );

        // verify the number of groups and absence of exclusions
        assertEquals(2, result.getGroups().size());
        assertTrue(result.getExcludedStudentIds().isEmpty());

        // verify the overall formation score
        assertEquals(0.9, result.getOverallScore(), DELTA);

        // verify the size and coverage score of each group
        for (MatchingGroupResult group : result.getGroups()) {

            assertEquals(4, group.getStudentIds().size());
            assertEquals(0.9, group.getScore(), DELTA);
            assertEquals(group.getScore(), group.getExplanation().coverageScore(), DELTA);
            assertEquals(8, group.getExplanation().competencies().size());
            assertTrue(group.getExplanation().weakCompetencies().isEmpty());
        }
    }

    // verify that similar matching groups students with identical profiles
    @Test
    void shouldGenerateSimilarFormation() {

        List<Long> studentIds = prepareMixedStudents();

        MatchingResult result = service.generateFormation(
                studentIds,
                FormationStrategy.SIMILAR
        );

        assertEquals(
                FormationStrategy.SIMILAR,
                result.getStrategy()
        );

        assertEquals(2, result.getGroups().size());

        // verify that students with the first profile are grouped together
        assertEquals(
                List.of(1L, 2L, 3L, 4L),
                result.getGroups().get(0).getStudentIds()
        );

        // verify that students with the second profile are grouped together
        assertEquals(
                List.of(5L, 6L, 7L, 8L),
                result.getGroups().get(1).getStudentIds()
        );

        // identical profiles must produce maximum similarity
        assertEquals(1.0, result.getOverallScore(), DELTA);
        for (MatchingGroupResult group : result.getGroups()) {
            assertEquals(group.getScore(), group.getExplanation().similarityScore(), DELTA);
            assertEquals(0.6, group.getExplanation().coverageScore(), DELTA);
            assertEquals(4, group.getExplanation().weakCompetencies().size());
        }
    }

    // verify that ineligible students are excluded and identified
    @Test
    void shouldExcludeIneligibleStudents() {

        List<Long> studentIds = prepareMixedStudents();

        // add two students without sufficient competency evidence
        studentIds.add(9L);
        studentIds.add(10L);

        when(studentRepository.existsById(9L))
                .thenReturn(true);

        when(studentRepository.existsById(10L))
                .thenReturn(true);

        when(eligibilityService.isEligible(9L))
                .thenReturn(false);

        when(eligibilityService.isEligible(10L))
                .thenReturn(false);

        MatchingResult result = service.generateFormation(
                studentIds,
                FormationStrategy.COMPLEMENTARY
        );

        // verify that excluded students are identified in the result
        assertEquals(
                List.of(9L, 10L),
                result.getExcludedStudentIds()
        );

        assertEquals(List.of(9L, 10L), result.getExclusions().stream()
                .map(MatchingResult.Exclusion::studentId).toList());
        assertTrue(result.getExclusions().stream().allMatch(exclusion ->
                exclusion.reason().contains("no completed onboarding")));

        // collect all students assigned to the generated groups
        List<Long> assignedIds = result.getGroups().stream()
                .flatMap(group -> group.getStudentIds().stream())
                .sorted()
                .toList();

        // verify that every eligible student is assigned exactly once
        assertEquals(
                List.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L),
                assignedIds
        );

        // excluded students must not have matching vectors
        verify(vectorService, never()).buildVector(9L);
        verify(vectorService, never()).buildVector(10L);
    }

    // verify that exclusions cannot result in invalid group sizes
    @Test
    void shouldRejectInvalidTotalAfterExclusions() {

        List<Long> studentIds = prepareMixedStudents();

        // exclude one student, leaving seven eligible students
        when(eligibilityService.isEligible(8L))
                .thenReturn(false);

        // seven students cannot be distributed into groups of four or five
        assertThrows(
                InvalidGroupConfigurationException.class,
                () -> service.generateFormation(
                        studentIds,
                        FormationStrategy.COMPLEMENTARY
                )
        );
    }

    // verify that a formation cannot be generated without eligible students
    @Test
    void shouldRejectFormationWithoutEligibleStudents() {

        List<Long> studentIds = List.of(1L, 2L, 3L, 4L);

        // simulate existing students who are all ineligible
        for (Long id : studentIds) {

            when(studentRepository.existsById(id))
                    .thenReturn(true);

            when(eligibilityService.isEligible(id))
                    .thenReturn(false);
        }

        assertThrows(
                InvalidGroupConfigurationException.class,
                () -> service.generateFormation(
                        studentIds,
                        FormationStrategy.SIMILAR
                )
        );

        // no competency vectors should be generated
        verifyNoInteractions(vectorService);
    }

    // verify that nonexistent students are rejected
    @Test
    void shouldRejectNonexistentStudent() {

        when(studentRepository.existsById(99L))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.generateFormation(
                        List.of(99L),
                        FormationStrategy.COMPLEMENTARY
                )
        );

        // verify that the exception contains the not found status
        assertEquals(404, exception.getStatusCode().value());

        // nonexistent students must not be processed further
        verifyNoInteractions(eligibilityService);
        verifyNoInteractions(vectorService);
    }

    // verify that duplicate student identifiers are rejected
    @Test
    void shouldRejectDuplicateStudentIds() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.generateFormation(
                        List.of(1L, 2L, 3L, 3L),
                        FormationStrategy.COMPLEMENTARY
                )
        );

        // input validation must occur before repository access
        verifyNoInteractions(studentRepository);
    }

    // verify that a null student list is rejected
    @Test
    void shouldRejectNullStudentList() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.generateFormation(
                        null,
                        FormationStrategy.COMPLEMENTARY
                )
        );
    }

    // verify that an empty student list is rejected
    @Test
    void shouldRejectEmptyStudentList() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.generateFormation(
                        List.of(),
                        FormationStrategy.COMPLEMENTARY
                )
        );
    }

    // verify that a matching strategy must be provided
    @Test
    void shouldRejectNullStrategy() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.generateFormation(
                        List.of(1L, 2L, 3L, 4L),
                        null
                )
        );
    }

    // verify that invalid student identifiers are rejected
    @Test
    void shouldRejectInvalidStudentIds() {

        // reject zero as a student identifier
        assertThrows(
                IllegalArgumentException.class,
                () -> service.generateFormation(
                        List.of(1L, 2L, 3L, 0L),
                        FormationStrategy.COMPLEMENTARY
                )
        );

        // reject negative student identifiers
        assertThrows(
                IllegalArgumentException.class,
                () -> service.generateFormation(
                        List.of(1L, 2L, 3L, -1L),
                        FormationStrategy.COMPLEMENTARY
                )
        );

        // reject null student identifiers
        assertThrows(
                IllegalArgumentException.class,
                () -> service.generateFormation(
                        Arrays.asList(1L, 2L, 3L, null),
                        FormationStrategy.COMPLEMENTARY
                )
        );
    }

    // verify that generated groups receive sequential numbers
    @Test
    void shouldAssignSequentialGroupNumbers() {

        List<Long> studentIds = prepareMixedStudents();

        MatchingResult result = service.generateFormation(
                studentIds,
                FormationStrategy.COMPLEMENTARY
        );

        // group numbering must start at one
        assertEquals(1, result.getGroups().get(0).getGroupNumber());
        assertEquals(2, result.getGroups().get(1).getGroupNumber());
    }

    // verify that matching produces deterministic results
    @Test
    void shouldProduceDeterministicFormation() {

        List<Long> studentIds = prepareMixedStudents();

        // reverse the input order without modifying the original list
        List<Long> reversedIds = new ArrayList<>(studentIds);

        Collections.reverse(reversedIds);

        // verify deterministic behavior for both matching strategies
        for (FormationStrategy strategy :
                FormationStrategy.values()) {

            MatchingResult first = service.generateFormation(
                    studentIds,
                    strategy
            );

            MatchingResult second = service.generateFormation(
                    reversedIds,
                    strategy
            );

            // verify that both formations have the same overall score
            assertEquals(
                    first.getOverallScore(),
                    second.getOverallScore(),
                    DELTA
            );

            // verify that both formations contain the same number of groups
            assertEquals(
                    first.getGroups().size(),
                    second.getGroups().size()
            );

            // compare the members and scores of each corresponding group
            for (int i = 0; i < first.getGroups().size(); i++) {

                assertEquals(
                        first.getGroups().get(i).getStudentIds(),
                        second.getGroups().get(i).getStudentIds()
                );

                assertEquals(
                        first.getGroups().get(i).getScore(),
                        second.getGroups().get(i).getScore(),
                        DELTA
                );
            }
        }
    }

    // verify that the overall score is the arithmetic mean of group scores
    @Test
    void shouldCalculateOverallScoreAsAverageOfGroupScores() {

        // create a group of five students with a score of 0.8
        MatchingGroupResult firstGroup =
                new MatchingGroupResult(
                        1,
                        List.of(1L, 2L, 3L, 4L, 5L),
                        0.8
                );

        // create a group of four students with a score of 0.6
        MatchingGroupResult secondGroup =
                new MatchingGroupResult(
                        2,
                        List.of(6L, 7L, 8L, 9L),
                        0.6
                );

        MatchingResult result = new MatchingResult(
                FormationStrategy.COMPLEMENTARY,
                List.of(firstGroup, secondGroup),
                List.of()
        );

        // each group contributes equally regardless of its size
        assertEquals(0.7, result.getOverallScore(), DELTA);
    }

    // create eight eligible students with two complementary competency profiles
    private List<Long> prepareMixedStudents() {

        List<Long> studentIds = new ArrayList<>();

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

            // build the competency vector for the current student
            StudentCompetencyVector vector =
                    new StudentCompetencyVector(id, scores);

            // simulate an existing student
            when(studentRepository.existsById(id))
                    .thenReturn(true);

            // simulate an eligible student
            when(eligibilityService.isEligible(id))
                    .thenReturn(true);

            // return the corresponding competency vector
            when(vectorService.buildVector(id))
                    .thenReturn(vector);

            studentIds.add(id);
        }

        return studentIds;
    }
}
