package upt.group5.studymatch.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import upt.group5.studymatch.model.DevelopmentGoal;

public interface DevelopmentGoalRepository
        extends JpaRepository<DevelopmentGoal, Long> {

    List<DevelopmentGoal> findByStudentIdOrderByIdAsc(Long studentId);

    boolean existsByStudentIdAndSkillId(Long studentId, Long skillId);

    // finds a goal only if it belongs to the given student
    Optional<DevelopmentGoal> findByIdAndStudentId(Long id, Long studentId);
}
