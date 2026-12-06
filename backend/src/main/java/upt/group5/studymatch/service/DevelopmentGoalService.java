package upt.group5.studymatch.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import upt.group5.studymatch.model.DevelopmentGoal;
import upt.group5.studymatch.model.Skill;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.repository.DevelopmentGoalRepository;
import upt.group5.studymatch.repository.SkillRepository;
import upt.group5.studymatch.repository.StudentRepository;

@Service
public class DevelopmentGoalService {

    static final int MIN_LEVEL = 1;
    static final int MAX_LEVEL = 3;

    private final DevelopmentGoalRepository goalRepository;
    private final StudentRepository studentRepository;
    private final SkillRepository skillRepository;

    public DevelopmentGoalService(
            DevelopmentGoalRepository goalRepository,
            StudentRepository studentRepository,
            SkillRepository skillRepository) {

        this.goalRepository = goalRepository;
        this.studentRepository = studentRepository;
        this.skillRepository = skillRepository;
    }

    public List<DevelopmentGoal> getGoals(Long studentId) {

        if (!studentRepository.existsById(studentId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Student not found"
            );
        }

        return goalRepository.findByStudentIdOrderByIdAsc(studentId);
    }

    public DevelopmentGoal addGoal(
            Long studentId,
            Long skillId,
            Integer targetLevel) {

        // 1. validate the request data
        if (skillId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Skill id is required"
            );
        }

        if (targetLevel == null
                || targetLevel < MIN_LEVEL
                || targetLevel > MAX_LEVEL) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Target level must be between 1 and 3"
            );
        }

        // 2. the student and the skill must exist
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"
                ));

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Skill not found"
                ));

        if (student.getCourse() != null && !CourseSkillCatalog.ids(student.getCourse()).contains(skillId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill is not in this course's catalogue");
        }
        if (student.getCourse() == null && !CourseSkillCatalog.LEGACY_NAMES.contains(skill.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enroll in the relevant course before creating this goal");
        }

        // 3. a student has at most one goal per skill
        if (goalRepository.existsByStudentIdAndSkillId(studentId, skillId)) {
            throw duplicateGoal();
        }

        // 4. save the goal; the database constraint also protects against
        // two requests arriving at the same time
        try {
            return goalRepository.saveAndFlush(
                    new DevelopmentGoal(student, skill, targetLevel)
            );
        } catch (DataIntegrityViolationException e) {
            throw duplicateGoal();
        }
    }

    public void deleteGoal(Long studentId, Long goalId) {

        // a goal of another student is reported as not found
        DevelopmentGoal goal = goalRepository
                .findByIdAndStudentId(goalId, studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Goal not found"
                ));

        goalRepository.delete(goal);
    }

    private ResponseStatusException duplicateGoal() {
        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                "The student already has a goal for this skill"
        );
    }
}
