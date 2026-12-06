package upt.group5.studymatch.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import upt.group5.studymatch.model.AcademicRecord;

public interface AcademicRecordRepository
        extends JpaRepository<AcademicRecord, Long> {

    boolean existsByStudentIdAndCourseUnitIdAndAssessmentName(
            Long studentId,
            Long courseUnitId,
            String assessmentName
    );

    List<AcademicRecord> findByStudentId(Long studentId);

    // ids of the students that have at least one academic record
    @Query("SELECT DISTINCT a.student.id FROM AcademicRecord a")
    List<Long> findDistinctStudentIds();
}