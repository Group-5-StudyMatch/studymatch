package upt.group5.studymatch.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import upt.group5.studymatch.model.SelfAssessment;

public interface SelfAssessmentRepository
        extends JpaRepository<SelfAssessment, Long> {

    List<SelfAssessment> findByStudentId(Long studentId);

    boolean existsByStudentIdAndSkillId(
            Long studentId,
            Long skillId
    );

    // ids of the students that assessed the given number of different skills
    @Query("""
            SELECT s.student.id FROM SelfAssessment s
            GROUP BY s.student.id
            HAVING COUNT(DISTINCT s.skill.id) = :required
            """)
    List<Long> findStudentIdsWithAllSkills(@Param("required") long required);
}