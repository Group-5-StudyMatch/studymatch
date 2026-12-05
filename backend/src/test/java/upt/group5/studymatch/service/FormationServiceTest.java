package upt.group5.studymatch.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import upt.group5.studymatch.dto.CreateFormationRequest;
import upt.group5.studymatch.dto.FormationResponse;
import upt.group5.studymatch.exception.InvalidGroupConfigurationException;
import upt.group5.studymatch.model.Formation;
import upt.group5.studymatch.model.FormationStrategy;
import upt.group5.studymatch.model.FormationStudent;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.repository.FormationRepository;
import upt.group5.studymatch.repository.FormationStudentRepository;
import upt.group5.studymatch.repository.GroupMemberRepository;
import upt.group5.studymatch.repository.StudentRepository;
import upt.group5.studymatch.repository.StudyGroupRepository;
import upt.group5.studymatch.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class FormationServiceTest {

    @Mock
    private FormationRepository formationRepository;

    @Mock
    private FormationStudentRepository formationStudentRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudyGroupRepository studyGroupRepository;

    @Mock
    private GroupMemberRepository groupMemberRepository;

    @Mock
    private MatchingService matchingService;

    @InjectMocks
    private FormationService formationService;

    @Test
    void shouldRejectNullRequest() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> formationService.createFormation(null, "teacher@test.com")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Formation request is required", exception.getReason());

        verifyNoInteractions(formationRepository);
    }

    @Test
    void shouldRejectBlankFormationName() {

        CreateFormationRequest request = new CreateFormationRequest(
                "   ",
                FormationStrategy.COMPLEMENTARY,
                List.of(1L, 2L, 3L, 4L)
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> formationService.createFormation(request, "teacher@test.com")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Formation name is required", exception.getReason());

        verifyNoInteractions(formationRepository);
    }

    @Test
    void shouldRejectFormationNameExceedingMaximumLength() {

        CreateFormationRequest request = new CreateFormationRequest(
                "a".repeat(256),
                FormationStrategy.SIMILAR,
                List.of(1L, 2L, 3L, 4L)
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> formationService.createFormation(request, "teacher@test.com")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals(
                "Formation name cannot exceed 255 characters",
                exception.getReason()
        );

        verifyNoInteractions(formationRepository);
    }

    @Test
    void shouldRejectMissingStrategy() {

        CreateFormationRequest request = new CreateFormationRequest(
                "Test formation",
                null,
                List.of(1L, 2L, 3L, 4L)
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> formationService.createFormation(request, "teacher@test.com")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Matching strategy is required", exception.getReason());

        verifyNoInteractions(formationRepository);
    }

    @Test
    void shouldRejectEmptyStudentSelection() {

        CreateFormationRequest request = new CreateFormationRequest(
                "Test formation",
                FormationStrategy.COMPLEMENTARY,
                List.of()
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> formationService.createFormation(request, "teacher@test.com")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals(
                "At least one student must be selected",
                exception.getReason()
        );

        verifyNoInteractions(formationRepository);
    }

    @Test
    void shouldRejectInvalidStudentId() {

        CreateFormationRequest request = new CreateFormationRequest(
                "Test formation",
                FormationStrategy.SIMILAR,
                List.of(1L, -2L, 3L, 4L)
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> formationService.createFormation(request, "teacher@test.com")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Invalid student ID", exception.getReason());

        verifyNoInteractions(formationRepository);
    }

    @Test
    void shouldRejectDuplicateStudentIds() {

        CreateFormationRequest request = new CreateFormationRequest(
                "Test formation",
                FormationStrategy.COMPLEMENTARY,
                List.of(1L, 2L, 2L, 4L)
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> formationService.createFormation(request, "teacher@test.com")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Duplicate student ID: 2", exception.getReason());

        verifyNoInteractions(formationRepository);
    }

    @Test
    void shouldRejectCreationWithoutAuthentication() {

        CreateFormationRequest request = new CreateFormationRequest(
                "Test formation",
                FormationStrategy.SIMILAR,
                List.of(1L, 2L, 3L, 4L)
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> formationService.createFormation(request, null)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        assertEquals("Authentication is required", exception.getReason());

        verifyNoInteractions(formationRepository);
    }

    @Test
    void shouldRejectGenerationForNonExistingFormation() {

        when(formationRepository.findByIdForUpdate(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> formationService.generateFormation(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Formation not found: 99", exception.getReason());

        verifyNoInteractions(matchingService);
    }

    @Test
    void shouldRejectAlreadyGeneratedFormation() {

        Formation formation = createFormation();

        when(formationRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(formation));

        when(studyGroupRepository.existsByFormationId(1L))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> formationService.generateFormation(1L)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verifyNoInteractions(matchingService);
        verifyNoInteractions(groupMemberRepository);
    }

    @Test
    void shouldReturnExcludedStudentsWhenGenerationFails() {

        Formation formation = createFormation();

        List<FormationStudent> selections = List.of(
                new FormationStudent(formation, createStudent(1L)),
                new FormationStudent(formation, createStudent(2L)),
                new FormationStudent(formation, createStudent(3L)),
                new FormationStudent(formation, createStudent(4L)),
                new FormationStudent(formation, createStudent(5L))
        );

        when(formationRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(formation));

        when(studyGroupRepository.existsByFormationId(1L))
                .thenReturn(false);

        when(formationStudentRepository
                .findByFormationIdOrderByStudentIdAsc(1L))
                .thenReturn(selections);

        when(matchingService.generateFormation(
                List.of(1L, 2L, 3L, 4L, 5L),
                FormationStrategy.COMPLEMENTARY
        )).thenThrow(
                new InvalidGroupConfigurationException(
                        3,
                        List.of(4L, 5L)
                )
        );

        InvalidGroupConfigurationException exception = assertThrows(
                InvalidGroupConfigurationException.class,
                () -> formationService.generateFormation(1L)
        );

        assertEquals(3, exception.getNumberOfStudents());
        assertEquals(
                List.of(4L, 5L),
                exception.getExcludedStudentIds()
        );

        verify(studyGroupRepository, never()).save(any());
        verifyNoInteractions(groupMemberRepository);
        verify(formationStudentRepository, never()).saveAll(any());
    }

    @Test
    void shouldReturnEmptyFormationList() {

        when(formationRepository.findAllByOrderByCreatedAtDescIdDesc())
                .thenReturn(List.of());

        assertTrue(formationService.getFormations().isEmpty());

        verifyNoInteractions(matchingService);
    }

    @Test
    void shouldRejectRetrievalOfNonExistingFormation() {

        when(formationRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> formationService.getFormation(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Formation not found: 99", exception.getReason());
    }

    @Test
    void shouldRejectInvalidFormationId() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> formationService.getFormation(-1L)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Invalid formation ID", exception.getReason());

        verifyNoInteractions(formationRepository);
    }

    @Test
    void shouldRetrieveFormationBeforeGeneration() {

        Formation formation = createFormation();

        when(formationRepository.findById(1L))
                .thenReturn(Optional.of(formation));

        when(formationStudentRepository
                .findByFormationIdOrderByStudentIdAsc(1L))
                .thenReturn(List.of(
                        new FormationStudent(formation, createStudent(1L)),
                        new FormationStudent(formation, createStudent(2L))
                ));

        when(studyGroupRepository.findByFormationIdOrderByNumberAsc(1L))
                .thenReturn(List.of());

        when(groupMemberRepository.findByFormationIdOrderByStudentIdAsc(1L))
                .thenReturn(List.of());

        FormationResponse response = formationService.getFormation(1L);

        assertEquals(1L, response.getId());
        assertEquals("Test formation", response.getName());
        assertEquals(FormationStrategy.COMPLEMENTARY, response.getStrategy());
        assertEquals(List.of(1L, 2L), response.getSelectedStudentIds());
        assertTrue(response.getGroups().isEmpty());
        assertTrue(response.getExcludedStudents().isEmpty());
        assertFalse(response.isGenerated());
        assertNull(response.getOverallScore());

        verifyNoInteractions(matchingService);
    }

    // creates a formation for unit testing
    private Formation createFormation() {

        Formation formation = new Formation(
                "Test formation",
                FormationStrategy.COMPLEMENTARY,
                10L
        );

        formation.setId(1L);

        return formation;
    }

    // creates a student with a predefined identifier
    private Student createStudent(Long id) {

        Student student = new Student(
                "99000" + id,
                "Student " + id,
                "student" + id + "@test.com"
        );

        student.setId(id);

        return student;
    }
}