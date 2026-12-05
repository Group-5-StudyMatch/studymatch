package upt.group5.studymatch.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import upt.group5.studymatch.model.StudyGroup;

@Repository
public interface StudyGroupRepository extends JpaRepository<StudyGroup, Long> {

    // retrieves all groups from a formation ordered by group number
    List<StudyGroup> findByFormationIdOrderByNumberAsc(Long formationId);

    // checks whether groups have already been generated for a formation
    boolean existsByFormationId(Long formationId);
}
