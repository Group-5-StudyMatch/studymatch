package upt.group5.studymatch.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import upt.group5.studymatch.model.*;
import upt.group5.studymatch.repository.*;

@Service
public class StudentWorkspaceService {
    private final UserRepository users;
    private final CourseUnitRepository units;
    private final GroupMemberRepository members;
    private final FormationStudentRepository selections;
    private final StudyGroupRepository groups;
    private final FormationRepository formations;
    private final GroupMessageRepository messages;

    public StudentWorkspaceService(UserRepository users, CourseUnitRepository units,
            GroupMemberRepository members, FormationStudentRepository selections,
            StudyGroupRepository groups, FormationRepository formations, GroupMessageRepository messages) {
        this.users = users; this.units = units; this.members = members; this.selections = selections;
        this.groups = groups; this.formations = formations; this.messages = messages;
    }

    public record Unit(Long id, String name) {}
    public record Teammate(Long studentId, String name, boolean self) {}
    public record Activity(Long formationId, String name, Long courseUnitId, String courseUnitName,
            LocalDateTime createdAt, LocalDateTime completedAt, Long groupId, Integer groupNumber,
            List<Teammate> teammates, String exclusionReason) {}
    public record Workspace(String courseName, List<Unit> units, List<Activity> activities) {}
    public record Message(Long id, String senderName, boolean self, String body, LocalDateTime sentAt) {}
    public record Conversation(boolean completed, List<Message> messages) {}

    private Student student(String email) {
        if (email == null || email.isBlank()) throw denied();
        return users.findByEmail(email).filter(u -> u.isActive() && u.getRole() == Role.STUDENT
                && u.getStudent() != null).map(User::getStudent).orElseThrow(StudentWorkspaceService::denied);
    }

    @Transactional(readOnly = true)
    public Workspace workspace(String email) {
        Student student = student(email);
        Long id = student.getId();
        Course course = student.getCourse();
        List<Unit> catalog = course == null ? List.of() : units.findByCourseIdOrderByNameAsc(course.getId())
                .stream().map(u -> new Unit(u.getId(), u.getName())).toList();
        List<Activity> activities = new ArrayList<>();
        Set<Long> assigned = new HashSet<>();
        for (GroupMember membership : members.findByStudentIdOrderByIdDesc(id)) {
            Formation f = membership.getFormation();
            StudyGroup group = membership.getGroup();
            List<Teammate> teammates = members.findByGroupIdOrderByStudentIdAsc(group.getId()).stream()
                    .map(m -> new Teammate(m.getStudent().getId(), m.getStudent().getName(),
                            id.equals(m.getStudent().getId()))).toList();
            activities.add(activity(f, group, teammates, null));
            assigned.add(f.getId());
        }
        // A student can see their own exclusion, but not draft or other groups' details.
        for (FormationStudent selection : selections.findByStudentIdOrderByIdDesc(id)) {
            Formation f = selection.getFormation();
            if (!assigned.contains(f.getId()) && selection.isExcluded() && groups.existsByFormationId(f.getId())) {
                activities.add(activity(f, null, List.of(), selection.getExclusionReason()));
            }
        }
        activities.sort(Comparator.comparing(Activity::createdAt).thenComparing(Activity::formationId).reversed());
        return new Workspace(course == null ? null : course.getName(), catalog, activities);
    }

    private Activity activity(Formation f, StudyGroup group, List<Teammate> teammates, String reason) {
        CourseUnit unit = f.getCourseUnit();
        return new Activity(f.getId(), f.getName(), unit == null ? null : unit.getId(),
                unit == null ? null : unit.getName(), f.getCreatedAt(), f.getCompletedAt(),
                group == null ? null : group.getId(), group == null ? null : group.getNumber(), teammates, reason);
    }

    private StudyGroup requireGroup(Long groupId, Student student) {
        // Same denial for missing and foreign groups: do not reveal their existence.
        if (!members.existsByGroupIdAndStudentId(groupId, student.getId())) throw denied();
        return groups.findById(groupId).orElseThrow(StudentWorkspaceService::denied);
    }

    private static Message view(GroupMessage m, Student student) {
        return new Message(m.getId(), m.getSender().getName(), m.getSender().getId().equals(student.getId()),
                m.getBody(), m.getSentAt());
    }

    @Transactional(readOnly = true)
    public Conversation conversation(String email, Long groupId) {
        Student student = student(email);
        StudyGroup group = requireGroup(groupId, student);
        List<Message> latest = new ArrayList<>(messages.findTop100ByGroupIdOrderByIdDesc(groupId).stream()
                .map(m -> view(m, student)).toList());
        Collections.reverse(latest);
        return new Conversation(group.getFormation().getCompletedAt() != null, latest);
    }

    @Transactional
    public Message send(String email, Long groupId, String body) {
        Student student = student(email);
        StudyGroup group = requireGroup(groupId, student);
        // Share the formation lock with generation, completion and manual group changes.
        Formation formation = formations.findByIdForUpdate(group.getFormation().getId())
                .orElseThrow(StudentWorkspaceService::denied);
        if (members.findByGroupIdAndStudentId(groupId, student.getId()).isEmpty()) throw denied();
        if (formation.getCompletedAt() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Completed projects are read-only");
        }
        if (body == null || body.isBlank() || body.length() > 2000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message must contain 1 to 2000 characters");
        }
        return view(messages.save(new GroupMessage(group, student, body.strip())), student);
    }

    private static ResponseStatusException denied() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
    }
}
