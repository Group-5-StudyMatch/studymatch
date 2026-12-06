package upt.group5.studymatch.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;
import org.springframework.web.server.ResponseStatusException;

import upt.group5.studymatch.model.CourseUnit;
import upt.group5.studymatch.model.CourseUnitSkill;
import upt.group5.studymatch.model.Skill;
import upt.group5.studymatch.repository.CourseUnitRepository;
import upt.group5.studymatch.repository.CourseUnitSkillRepository;
import upt.group5.studymatch.repository.SkillRepository;

public class CourseUnitSkillServiceTest {

    @Mock
    private CourseUnitSkillRepository courseUnitSkillRepository;

    @Mock
    private CourseUnitRepository courseUnitRepository;

    @Mock
    private SkillRepository skillRepository;

    private CourseUnitSkillService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        service = new CourseUnitSkillService(
                courseUnitSkillRepository,
                courseUnitRepository,
                skillRepository
        );
    }

    @Test
    void shouldRejectInvalidWeight() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.addSkillToCourseUnit(
                                1L, 1L, 1.5
                        )
                );

        assertEquals(400, exception.getStatusCode().value());

        verifyNoInteractions(
                courseUnitRepository,
                skillRepository,
                courseUnitSkillRepository
        );
    }

    @Test
    void shouldRejectDuplicateAssociation() {

        when(courseUnitRepository.findById(1L))
                .thenReturn(Optional.of(mock(CourseUnit.class)));

        when(skillRepository.findById(1L))
                .thenReturn(Optional.of(mock(Skill.class)));

        when(courseUnitSkillRepository
                .existsByCourseUnitIdAndSkillId(1L, 1L))
                .thenReturn(true);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.addSkillToCourseUnit(
                                1L, 1L, 0.9
                        )
                );

        assertEquals(409, exception.getStatusCode().value());

        verify(courseUnitSkillRepository, never())
                .save(any(CourseUnitSkill.class));
    }

    @Test
    void shouldAllowValidAssociation() {

        CourseUnit courseUnit = mock(CourseUnit.class);
        Skill skill = mock(Skill.class);

        when(courseUnitRepository.findById(1L))
                .thenReturn(Optional.of(courseUnit));

        when(skillRepository.findById(1L))
                .thenReturn(Optional.of(skill));

        when(courseUnitSkillRepository
                .existsByCourseUnitIdAndSkillId(1L, 1L))
                .thenReturn(false);

        when(courseUnitSkillRepository
                .save(any(CourseUnitSkill.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CourseUnitSkill result =
                service.addSkillToCourseUnit(1L, 1L, 0.9);

        assertNotNull(result);
        assertEquals(0.9, result.getWeight());
        assertSame(courseUnit, result.getCourseUnit());
        assertSame(skill, result.getSkill());

        verify(courseUnitSkillRepository)
                .save(any(CourseUnitSkill.class));
    }

    // q7 coverage improvements

    @Test
    void shouldRejectNullWeight() {
        assertInvalidWeight(null, false);
    }

    @Test
    void shouldRejectNonFiniteWeights() {
        assertInvalidWeight(Double.NaN, false);
        assertInvalidWeight(Double.POSITIVE_INFINITY, false);
        assertInvalidWeight(Double.NEGATIVE_INFINITY, false);
    }

    @Test
    void shouldRejectNegativeWeight() {
        assertInvalidWeight(-0.1, false);
    }

    @Test
    void shouldRejectMissingCourseUnit() {

        when(courseUnitRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.addSkillToCourseUnit(99L, 1L, 0.5)
        );

        assertEquals(404, exception.getStatusCode().value());
        assertEquals("Course unit not found", exception.getReason());

        verifyNoInteractions(
                skillRepository,
                courseUnitSkillRepository
        );
    }

    @Test
    void shouldRejectMissingSkill() {

        when(courseUnitRepository.findById(1L))
                .thenReturn(Optional.of(mock(CourseUnit.class)));

        when(skillRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.addSkillToCourseUnit(1L, 99L, 0.5)
        );

        assertEquals(404, exception.getStatusCode().value());
        assertEquals("Skill not found", exception.getReason());

        verifyNoInteractions(courseUnitSkillRepository);
    }

    @Test
    void shouldRejectInvalidWeightsWhenSaving() {

        assertInvalidWeight(null, true);
        assertInvalidWeight(Double.NaN, true);
        assertInvalidWeight(Double.POSITIVE_INFINITY, true);
        assertInvalidWeight(Double.NEGATIVE_INFINITY, true);
        assertInvalidWeight(-0.1, true);
        assertInvalidWeight(1.1, true);
    }

    @Test
    void shouldRejectMissingCourseUnitWhenSavingWeight() {

        when(courseUnitRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.saveWeight(99L, 1L, 0.5)
        );

        assertEquals(404, exception.getStatusCode().value());
        assertEquals("Course unit not found", exception.getReason());

        verifyNoInteractions(
                skillRepository,
                courseUnitSkillRepository
        );
    }

    @Test
    void shouldUpdateExistingAssociationWeight() {

        CourseUnit courseUnit = mock(CourseUnit.class);

        Skill targetSkill = mock(Skill.class);
        Skill otherSkill = mock(Skill.class);

        when(targetSkill.getId()).thenReturn(1L);
        when(otherSkill.getId()).thenReturn(2L);

        CourseUnitSkill existing =
                new CourseUnitSkill(courseUnit, targetSkill, 0.2);

        CourseUnitSkill other =
                new CourseUnitSkill(courseUnit, otherSkill, 0.4);

        when(courseUnitRepository.findById(1L))
                .thenReturn(Optional.of(courseUnit));

        when(courseUnitSkillRepository.findByCourseUnitId(1L))
                .thenReturn(List.of(other, existing));

        when(courseUnitSkillRepository.save(existing))
                .thenReturn(existing);

        CourseUnitSkill result =
                service.saveWeight(1L, 1L, 0.8);

        assertSame(existing, result);
        assertEquals(0.8, result.getWeight());
        assertEquals(0.4, other.getWeight());

        verify(courseUnitSkillRepository).save(existing);
        verifyNoInteractions(skillRepository);
    }

    @Test
    void shouldCreateAssociationWhenSavingNewWeight() {

        CourseUnit courseUnit = mock(CourseUnit.class);
        Skill skill = mock(Skill.class);

        when(courseUnitRepository.findById(1L))
                .thenReturn(Optional.of(courseUnit));

        when(skillRepository.findById(1L))
                .thenReturn(Optional.of(skill));

        when(courseUnitSkillRepository.findByCourseUnitId(1L))
                .thenReturn(List.of());

        when(courseUnitSkillRepository
                .existsByCourseUnitIdAndSkillId(1L, 1L))
                .thenReturn(false);

        when(courseUnitSkillRepository.save(any(CourseUnitSkill.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CourseUnitSkill result =
                service.saveWeight(1L, 1L, 0.5);

        assertNotNull(result);
        assertSame(courseUnit, result.getCourseUnit());
        assertSame(skill, result.getSkill());
        assertEquals(0.5, result.getWeight());

        verify(courseUnitSkillRepository)
                .save(any(CourseUnitSkill.class));
    }

    @Test
    void shouldRetrieveSkillsAndRejectUnknownCourseUnit() {

        CourseUnit courseUnit = mock(CourseUnit.class);
        Skill skill = mock(Skill.class);

        CourseUnitSkill association =
                new CourseUnitSkill(courseUnit, skill, 0.5);

        when(courseUnitRepository.existsById(1L))
                .thenReturn(true);

        when(courseUnitSkillRepository.findByCourseUnitId(1L))
                .thenReturn(List.of(association));

        List<CourseUnitSkill> result =
                service.getSkillsByCourseUnit(1L);

        assertEquals(1, result.size());
        assertSame(association, result.get(0));

        when(courseUnitRepository.existsById(99L))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.getSkillsByCourseUnit(99L)
        );

        assertEquals(404, exception.getStatusCode().value());
        assertEquals("Course unit not found", exception.getReason());

        verify(courseUnitSkillRepository, never())
                .findByCourseUnitId(99L);
    }

    private void assertInvalidWeight(Double weight, boolean update) {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> {
                    if (update) {
                        service.saveWeight(1L, 1L, weight);
                    } else {
                        service.addSkillToCourseUnit(1L, 1L, weight);
                    }
                }
        );

        assertEquals(400, exception.getStatusCode().value());

        assertEquals(
                "Weight must be between 0.0 and 1.0",
                exception.getReason()
        );

        verifyNoInteractions(
                courseUnitRepository,
                skillRepository,
                courseUnitSkillRepository
        );
    }
}