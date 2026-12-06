package upt.group5.studymatch.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import upt.group5.studymatch.model.*;
import upt.group5.studymatch.repository.*;

@Service
@Transactional(readOnly = true)
public class AcademicScopeService {
    private final UserRepository users;
    private final StudentRepository students;
    private final FormationRepository formations;
    private final FormationStudentRepository selections;
    private final GroupMemberRepository members;

    public AcademicScopeService(UserRepository users, StudentRepository students,
            FormationRepository formations, FormationStudentRepository selections,
            GroupMemberRepository members) {
        this.users = users; this.students = students; this.formations = formations;
        this.selections = selections; this.members = members;
    }

    public static boolean isTeacher() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER"));
    }

    private User teacher() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null ? null : users.findByEmail(auth.getName())
                .filter(u -> u.isActive() && u.getRole() == Role.TEACHER).orElse(null);
    }

    private Set<Long> coursesOf(User teacher) {
        if (teacher == null) return Set.of();
        return teacher.getTeachingUnits().stream().map(u -> u.getCourse().getId())
                .collect(Collectors.toSet());
    }

    public boolean canSee(User teacher, Long studentId) {
        var courseIds = coursesOf(teacher);
        return students.findById(studentId)
                .map(s -> s.getCourse() != null && courseIds.contains(s.getCourse().getId()))
                .orElse(false);
    }

    public Set<Long> visibleCourseIds() { return coursesOf(teacher()); }

    public Set<Long> visibleUnitIds() {
        User teacher = teacher();
        if (teacher == null) return Set.of();
        return teacher.getTeachingUnits().stream().map(CourseUnit::getId).collect(Collectors.toSet());
    }

    public List<Student> visibleStudents(List<Student> all) {
        if (!isTeacher()) return all;
        Set<Long> ids = visibleCourseIds();
        return all.stream().filter(s -> s.getCourse() != null && ids.contains(s.getCourse().getId())).toList();
    }

    public void requireGrade(Long studentId, Long unitId) {
        if (!isTeacher()) return;
        User teacher = teacher();
        Student student = students.findById(studentId).orElseThrow(() -> denied());
        if (teacher == null || student.getCourse() == null || teacher.getTeachingUnits().stream().noneMatch(u ->
                u.getId().equals(unitId) && u.getCourse().getId().equals(student.getCourse().getId()))) {
            throw denied();
        }
    }

    private boolean validSelection(List<Student> cohort, Set<Long> allowed) {
        if (cohort.isEmpty() || cohort.stream().anyMatch(s -> s.getCourse() == null)) return false;
        Set<Long> courseIds = cohort.stream().map(s -> s.getCourse().getId()).collect(Collectors.toSet());
        return courseIds.size() == 1 && allowed.containsAll(courseIds);
    }

    public void requireSelection(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return;
        var cohort = students.findAllById(ids);
        if (isTeacher() && (cohort.size() != new HashSet<>(ids).size() || !validSelection(cohort, visibleCourseIds()))) throw denied();
        if (cohort.stream().map(s -> s.getCourse() == null ? null : s.getCourse().getId()).distinct().count() > 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select students from a single course");
        }
    }

    public boolean canAccessFormation(Long id) {
        if (!isTeacher()) return true;
        // Linked projects are accessible only to teachers assigned to that specific unit.
        var formation = formations.findById(id).orElse(null);
        if (formation == null) return false;
        if (formation.getCourseUnit() != null && !visibleUnitIds().contains(formation.getCourseUnit().getId())) return false;
        // Check the actual cohort, not merely the person who created the formation.
        List<Student> cohort = selections.findByFormationIdOrderByStudentIdAsc(id).stream()
                .map(FormationStudent::getStudent).toList();
        if (cohort.isEmpty()) {
            cohort = members.findByFormationIdOrderByStudentIdAsc(id).stream().map(GroupMember::getStudent).toList();
        }
        return validSelection(cohort, visibleCourseIds());
    }

    public void requireComparableFormation(Long id) {
        requireFormation(id);
        var cohort = selections.findByFormationIdOrderByStudentIdAsc(id).stream().map(FormationStudent::getStudent).toList();
        if (cohort.isEmpty()) cohort = members.findByFormationIdOrderByStudentIdAsc(id).stream().map(GroupMember::getStudent).toList();
        if (cohort.stream().map(s -> s.getCourse() == null ? null : s.getCourse().getId()).distinct().count() > 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Formation contains students from different courses");
        }
    }

    public void requireFormation(Long id) {
        if (!isTeacher()) return;
        if (!formations.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Formation not found");
        if (!canAccessFormation(id)) throw denied();
    }

    private static ResponseStatusException denied() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "Outside your assigned academic scope");
    }
}
