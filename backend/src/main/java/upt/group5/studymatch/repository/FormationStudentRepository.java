package upt.group5.studymatch.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import upt.group5.studymatch.model.FormationStudent;

@Repository
public interface FormationStudentRepository
        extends JpaRepository<FormationStudent, Long> {

    List<FormationStudent> findByStudentIdOrderByIdDesc(Long studentId);

    // retrieves all selected students from a formation ordered by student id
    List<FormationStudent> findByFormationIdOrderByStudentIdAsc(
            Long formationId
    );

    // retrieves all excluded students from a formation ordered by student id
    List<FormationStudent> findByFormationIdAndExcludedTrueOrderByStudentIdAsc(
            Long formationId
    );
}
