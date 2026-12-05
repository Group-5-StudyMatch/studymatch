package upt.group5.studymatch.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import upt.group5.studymatch.model.GroupMember;

@Repository
public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {

    // retrieves all members from a group ordered by student id
    List<GroupMember> findByGroupIdOrderByStudentIdAsc(Long groupId);

    // retrieves all members from a formation ordered by student id
    List<GroupMember> findByFormationIdOrderByStudentIdAsc(Long formationId);
}
