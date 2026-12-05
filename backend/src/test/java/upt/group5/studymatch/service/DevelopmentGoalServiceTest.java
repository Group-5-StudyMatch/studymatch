package upt.group5.studymatch.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.server.ResponseStatusException;

import upt.group5.studymatch.model.DevelopmentGoal;
import upt.group5.studymatch.model.Skill;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.repository.DevelopmentGoalRepository;
import upt.group5.studymatch.repository.SkillRepository;
import upt.group5.studymatch.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class DevelopmentGoalServiceTest {

    @Mock
    private DevelopmentGoalRepository goalRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private SkillRepository skillRepository;

    private DevelopmentGoalService service;

    private Student student;
    private Skill skill;

    @BeforeEach
    void setUp() {
        service = new DevelopmentGoalService(
                goalRepository,
                studentRepository,
                skillRepository
        );

        student = new Student("20261001", "Test Student", "test@example.com");
        skill = new Skill("Programming");
    }

    // reading goals

    @Test
    void shouldReturnEmptyListWhenStudentHasNoGoals() {

        when(studentRepository.existsById(1L)).thenReturn(true);
        when(goalRepository.findByStudentIdOrderByIdAsc(1L))
                .thenReturn(List.of());

        assertTrue(service.getGoals(1L).isEmpty());
    }

    @Test
    void shouldReturnTheGoalsOfTheStudent() {

        DevelopmentGoal goal = new DevelopmentGoal(student, skill, 2);

        when(studentRepository.existsById(1L)).thenReturn(true);
        when(goalRepository.findByStudentIdOrderByIdAsc(1L))
                .thenReturn(List.of(goal));

        List<DevelopmentGoal> result = service.getGoals(1L);

        assertEquals(1, result.size());
        assertSame(goal, result.get(0));
    }

    @Test
    void shouldReturn404WhenListingGoalsOfUnknownStudent() {

        when(studentRepository.existsById(99L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.getGoals(99L)
        );

        assertEquals(404, exception.getStatusCode().value());
        assertEquals("Student not found", exception.getReason());
        verifyNoInteractions(goalRepository);
    }

    // creating goals

    @Test
    void shouldCreateGoalWithTheGivenStudentSkillAndLevel() {

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(skillRepository.findById(2L)).thenReturn(Optional.of(skill));
        when(goalRepository.existsByStudentIdAndSkillId(1L, 2L))
                .thenReturn(false);
        when(goalRepository.saveAndFlush(any(DevelopmentGoal.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DevelopmentGoal created = service.addGoal(1L, 2L, 3);

        ArgumentCaptor<DevelopmentGoal> captor =
                ArgumentCaptor.forClass(DevelopmentGoal.class);
        verify(goalRepository).saveAndFlush(captor.capture());

        assertSame(created, captor.getValue());
        assertSame(student, created.getStudent());
        assertSame(skill, created.getSkill());
        assertEquals(3, created.getTargetLevel());
    }

    @Test
    void shouldAcceptTheLowestAndHighestLevel() {

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(skillRepository.findById(2L)).thenReturn(Optional.of(skill));
        when(goalRepository.existsByStudentIdAndSkillId(1L, 2L))
                .thenReturn(false);
        when(goalRepository.saveAndFlush(any(DevelopmentGoal.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals(1, service.addGoal(1L, 2L, 1).getTargetLevel());
        assertEquals(3, service.addGoal(1L, 2L, 3).getTargetLevel());
    }

    @Test
    void shouldReturn400WhenTargetLevelIsBelowOne() {
        assertBadRequest(
                () -> service.addGoal(1L, 2L, 0),
                "Target level must be between 1 and 3"
        );
    }

    @Test
    void shouldReturn400WhenTargetLevelIsAboveThree() {
        assertBadRequest(
                () -> service.addGoal(1L, 2L, 4),
                "Target level must be between 1 and 3"
        );
    }

    @Test
    void shouldReturn400WhenTargetLevelIsMissing() {
        assertBadRequest(
                () -> service.addGoal(1L, 2L, null),
                "Target level must be between 1 and 3"
        );
    }

    @Test
    void shouldReturn400WhenSkillIdIsMissing() {
        assertBadRequest(
                () -> service.addGoal(1L, null, 2),
                "Skill id is required"
        );
    }

    @Test
    void shouldReturn404WhenStudentDoesNotExist() {

        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.addGoal(99L, 2L, 2)
        );

        assertEquals(404, exception.getStatusCode().value());
        assertEquals("Student not found", exception.getReason());
        verify(goalRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldReturn404WhenSkillDoesNotExist() {

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(skillRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.addGoal(1L, 99L, 2)
        );

        assertEquals(404, exception.getStatusCode().value());
        assertEquals("Skill not found", exception.getReason());
        verify(goalRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldReturn409WhenStudentAlreadyHasAGoalForTheSkill() {

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(skillRepository.findById(2L)).thenReturn(Optional.of(skill));
        when(goalRepository.existsByStudentIdAndSkillId(1L, 2L))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.addGoal(1L, 2L, 2)
        );

        assertEquals(409, exception.getStatusCode().value());
        assertEquals(
                "The student already has a goal for this skill",
                exception.getReason()
        );
        verify(goalRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldReturn409WhenTheDatabaseRejectsADuplicateGoal() {

        // two requests for the same skill can pass the exists check together
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(skillRepository.findById(2L)).thenReturn(Optional.of(skill));
        when(goalRepository.existsByStudentIdAndSkillId(1L, 2L))
                .thenReturn(false);
        when(goalRepository.saveAndFlush(any(DevelopmentGoal.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.addGoal(1L, 2L, 2)
        );

        assertEquals(409, exception.getStatusCode().value());
    }

    // deleting goals

    @Test
    void shouldDeleteTheGoalOfTheStudent() {

        DevelopmentGoal goal = new DevelopmentGoal(student, skill, 2);

        when(goalRepository.findByIdAndStudentId(5L, 1L))
                .thenReturn(Optional.of(goal));

        service.deleteGoal(1L, 5L);

        verify(goalRepository).delete(goal);
    }

    @Test
    void shouldReturn404WhenGoalDoesNotExistOrBelongsToAnotherStudent() {

        // findByIdAndStudentId finds nothing for a goal of another student
        when(goalRepository.findByIdAndStudentId(5L, 1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.deleteGoal(1L, 5L)
        );

        assertEquals(404, exception.getStatusCode().value());
        assertEquals("Goal not found", exception.getReason());
        verify(goalRepository, never()).delete(any(DevelopmentGoal.class));
    }

    // helper

    private void assertBadRequest(
            org.junit.jupiter.api.function.Executable call,
            String message) {

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class, call);

        assertEquals(400, exception.getStatusCode().value());
        assertEquals(message, exception.getReason());
        verifyNoInteractions(studentRepository, skillRepository, goalRepository);
    }
}
