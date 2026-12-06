package upt.group5.studymatch.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import upt.group5.studymatch.model.*;
import upt.group5.studymatch.repository.*;

@Service
public class ActivityManagementService {
    private final FormationRepository formations;
    private final FormationStudentRepository selections;
    private final GroupMemberRepository members;
    private final StudyGroupRepository groups;
    private final CourseUnitRepository units;
    private final UserRepository users;
    private final AcademicScopeService scope;

    public ActivityManagementService(FormationRepository formations, FormationStudentRepository selections,
            GroupMemberRepository members, StudyGroupRepository groups, CourseUnitRepository units,
            UserRepository users, AcademicScopeService scope) {
        this.formations = formations; this.selections = selections; this.members = members;
        this.groups = groups; this.units = units; this.users = users; this.scope = scope;
    }

    private User staff(String email) {
        if (email == null || email.isBlank()) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        return users.findByEmail(email).filter(u -> u.isActive() && (u.getRole() == Role.ADMIN
                || u.getRole() == Role.TEACHER)).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied"));
    }

    private Formation lock(Long id) {
        return formations.findByIdForUpdate(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Formation not found"));
    }

    @Transactional
    public void attach(Long id, Long unitId, String email) {
        User actor = staff(email);
        Formation formation = lock(id);
        scope.requireFormation(id);
        if (formation.getCourseUnit() != null || formation.getCompletedAt() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only unclassified, unfinished projects can be linked");
        }
        CourseUnit unit = units.findById(unitId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Course unit not found"));
        ActivityRules.requireUnitAccess(actor, unit);
        List<Student> cohort = selections.findByFormationIdOrderByStudentIdAsc(id).stream()
                .map(FormationStudent::getStudent).toList();
        if (cohort.isEmpty()) cohort = members.findByFormationIdOrderByStudentIdAsc(id).stream()
                .map(GroupMember::getStudent).toList();
        ActivityRules.requireCohort(cohort, unit);
        formation.setCourseUnit(unit);
    }

    @Transactional
    public void setCompleted(Long id, boolean completed, String email) {
        User actor = staff(email);
        Formation formation = lock(id);
        scope.requireFormation(id);
        if (formation.getCourseUnit() != null) ActivityRules.requireUnitAccess(actor, formation.getCourseUnit());
        if (!groups.existsByFormationId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Generate groups before changing project status");
        }
        if (completed && formation.getCompletedAt() == null) formation.setCompletedAt(LocalDateTime.now());
        if (!completed) formation.setCompletedAt(null);
    }
}
