package upt.group5.studymatch.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import upt.group5.studymatch.model.DevelopmentGoal;
import upt.group5.studymatch.model.Skill;
import upt.group5.studymatch.model.Student;

@DataJpaTest
class DevelopmentGoalRepositoryTest {

    @Autowired
    private DevelopmentGoalRepository goalRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SkillRepository skillRepository;

    private Student student;
    private Student otherStudent;
    private Skill programming;
    private Skill mathematics;

    @BeforeEach
    void setUp() {
        student = studentRepository.save(
                new Student("20269001", "Goal Student", "goal.student@example.com")
        );
        otherStudent = studentRepository.save(
                new Student("20269002", "Other Student", "goal.other@example.com")
        );
        programming = skillRepository.save(new Skill("Goal Test Programming"));
        mathematics = skillRepository.save(new Skill("Goal Test Mathematics"));
    }

    @Test
    void shouldSaveGoalWithGeneratedIdAndCreationDate() {

        DevelopmentGoal saved = goalRepository.saveAndFlush(
                new DevelopmentGoal(student, programming, 2)
        );

        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertEquals(2, saved.getTargetLevel());
    }

    @Test
    void shouldRejectSecondGoalForTheSameStudentAndSkill() {

        goalRepository.saveAndFlush(
                new DevelopmentGoal(student, programming, 2)
        );

        assertThrows(
                DataIntegrityViolationException.class,
                () -> goalRepository.saveAndFlush(
                        new DevelopmentGoal(student, programming, 3)
                )
        );
    }

    @Test
    void shouldAllowTheSameSkillForDifferentStudents() {

        goalRepository.saveAndFlush(
                new DevelopmentGoal(student, programming, 2)
        );

        DevelopmentGoal other = goalRepository.saveAndFlush(
                new DevelopmentGoal(otherStudent, programming, 2)
        );

        assertNotNull(other.getId());
    }

    @Test
    void shouldListOnlyTheGoalsOfTheStudent() {

        goalRepository.save(new DevelopmentGoal(student, programming, 1));
        goalRepository.save(new DevelopmentGoal(student, mathematics, 3));
        goalRepository.save(new DevelopmentGoal(otherStudent, programming, 2));

        assertEquals(
                2,
                goalRepository.findByStudentIdOrderByIdAsc(student.getId()).size()
        );
    }

    @Test
    void shouldCheckIfTheStudentHasAGoalForTheSkill() {

        goalRepository.save(new DevelopmentGoal(student, programming, 1));

        assertTrue(goalRepository.existsByStudentIdAndSkillId(
                student.getId(), programming.getId()));
        assertFalse(goalRepository.existsByStudentIdAndSkillId(
                student.getId(), mathematics.getId()));
    }

    @Test
    void shouldNotFindAGoalThroughAnotherStudent() {

        DevelopmentGoal goal = goalRepository.save(
                new DevelopmentGoal(student, programming, 1)
        );

        assertTrue(goalRepository
                .findByIdAndStudentId(goal.getId(), student.getId())
                .isPresent());
        assertTrue(goalRepository
                .findByIdAndStudentId(goal.getId(), otherStudent.getId())
                .isEmpty());
    }
}
