package upt.group5.studymatch.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import upt.group5.studymatch.model.*;
import upt.group5.studymatch.repository.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {"app.security.enabled=true", "app.jwt.secret=StudyMatchTestSecretKeyWithAtLeast32Characters"})
@Transactional
class StudentWorkspaceApiTest {
    @Autowired MockMvc mvc;
    @Autowired CourseRepository courses;
    @Autowired CourseUnitRepository units;
    @Autowired StudentRepository students;
    @Autowired UserRepository users;
    @Autowired FormationRepository formations;
    @Autowired FormationStudentRepository selections;
    @Autowired StudyGroupRepository groups;
    @Autowired GroupMemberRepository members;
    @Autowired GroupMessageRepository messages;
    CourseUnit unit, otherUnit, outsideUnit;
    User alice, bob, outsider, teacher, unrelatedTeacher;
    Formation project;
    StudyGroup team, otherTeam;
    GroupMember aliceMembership;

    @BeforeEach void setup() {
        String key = UUID.randomUUID().toString();
        Course course = courses.save(new Course("Workspace degree " + key));
        Course other = courses.save(new Course("Other degree " + key));
        unit = units.save(new CourseUnit("Project unit", course));
        otherUnit = units.save(new CourseUnit("Other unit", course));
        outsideUnit = units.save(new CourseUnit("Outside unit", other));
        alice = student("Alice", key, course);
        bob = student("Bob", key, course);
        outsider = student("Outside", key, course);
        teacher = new User("teacher"+key+"@test.com", "hash", Role.TEACHER);
        teacher.setTeachingUnits(Set.of(unit)); teacher = users.save(teacher);
        unrelatedTeacher = new User("unrelated"+key+"@test.com", "hash", Role.TEACHER);
        unrelatedTeacher.setTeachingUnits(Set.of(otherUnit)); unrelatedTeacher = users.save(unrelatedTeacher);
        project = new Formation("Workspace project", FormationStrategy.SIMILAR, teacher.getId());
        project.setCourseUnit(unit); project = formations.save(project);
        team = groups.save(new StudyGroup(project, 1, new BigDecimal("0.8")));
        otherTeam = groups.save(new StudyGroup(project, 2, new BigDecimal("0.8")));
        for (User u : List.of(alice,bob,outsider)) selections.save(new FormationStudent(project, u.getStudent()));
        aliceMembership = members.save(new GroupMember(team, alice.getStudent()));
        members.save(new GroupMember(team,bob.getStudent()));
        members.save(new GroupMember(otherTeam,outsider.getStudent()));
    }

    private User student(String name, String key, Course course) {
        Student s = new Student(name+key, name, name+key+"@test.com");
        s.setCourse(course); s = students.save(s);
        User u = new User(s.getEmail(), "hash", Role.STUDENT); u.setStudent(s);
        return users.save(u);
    }

    private ResultActions chat(User who, Long groupId) throws Exception {
        return mvc.perform(get("/api/me/groups/{id}/messages",groupId).with(user(who.getEmail()).roles(who.getRole().name())));
    }
    private ResultActions send(User who, Long groupId, String body) throws Exception {
        return mvc.perform(post("/api/me/groups/{id}/messages",groupId).with(user(who.getEmail()).roles(who.getRole().name()))
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }
    private ResultActions create(User who, CourseUnit subject) throws Exception {
        return mvc.perform(post("/api/formations").with(user(who.getEmail()).roles(who.getRole().name()))
                .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"New project\",\"strategy\":\"SIMILAR\",\"courseUnitId\":"+subject.getId()+",\"studentIds\":["+alice.getStudent().getId()+"]}"));
    }

    @Test void workspaceShowsOwnGroupAndDegreeUnitsOnly() throws Exception {
        mvc.perform(get("/api/me/activities").with(user(alice.getEmail()).roles("STUDENT")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.units.length()").value(2))
                .andExpect(jsonPath("$.activities.length()").value(1))
                .andExpect(jsonPath("$.activities[0].name").value("Workspace project"))
                .andExpect(jsonPath("$.activities[0].courseUnitId").value(unit.getId()))
                .andExpect(jsonPath("$.activities[0].groupId").value(team.getId()))
                .andExpect(jsonPath("$.activities[0].teammates.length()").value(2))
                .andExpect(jsonPath("$.activities[0].teammates[0].self").value(true));
    }
    @Test void messagesPersistAndAreVisibleToTeammate() throws Exception {
        send(alice,team.getId(),"{\"body\":\"Hello team\"}").andExpect(status().isCreated())
                .andExpect(jsonPath("$.self").value(true));
        chat(bob,team.getId()).andExpect(status().isOk()).andExpect(jsonPath("$.messages[0].body").value("Hello team"))
                .andExpect(jsonPath("$.messages[0].senderName").value("Alice"))
                .andExpect(jsonPath("$.messages[0].self").value(false));
        assertEquals(1,messages.findTop100ByGroupIdOrderByIdDesc(team.getId()).size());
    }
    @Test void nonMemberCannotReadOrSendEvenInSameFormation() throws Exception {
        chat(outsider,team.getId()).andExpect(status().isForbidden());
        send(outsider,team.getId(),"{\"body\":\"Not allowed\"}").andExpect(status().isForbidden());
        chat(alice,otherTeam.getId()).andExpect(status().isForbidden());
        assertEquals(0,messages.findTop100ByGroupIdOrderByIdDesc(team.getId()).size());
    }
    @Test void formerMemberLosesAccessAfterGroupChange() throws Exception {
        send(alice,team.getId(),"{\"body\":\"Before move\"}").andExpect(status().isCreated());
        aliceMembership.setGroup(otherTeam); members.saveAndFlush(aliceMembership);
        chat(alice,team.getId()).andExpect(status().isForbidden());
        send(alice,team.getId(),"{\"body\":\"After move\"}").andExpect(status().isForbidden());
        chat(alice,otherTeam.getId()).andExpect(status().isOk());
    }
    @Test void completedProjectIsReadOnlyAndCanBeReopened() throws Exception {
        mvc.perform(put("/api/formations/{id}/activity/status",project.getId()).with(user(teacher.getEmail()).roles("TEACHER"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"completed\":true}")).andExpect(status().isNoContent());
        chat(alice,team.getId()).andExpect(status().isOk()).andExpect(jsonPath("$.completed").value(true));
        send(alice,team.getId(),"{\"body\":\"Blocked\"}").andExpect(status().isConflict());
        mvc.perform(put("/api/formations/{id}/activity/status",project.getId()).with(user(teacher.getEmail()).roles("TEACHER"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"completed\":false}")).andExpect(status().isNoContent());
        send(alice,team.getId(),"{\"body\":\"Reopened\"}").andExpect(status().isCreated());
    }
    @Test void rejectsBlankMessagesAndUnauthenticatedAccess() throws Exception {
        send(alice,team.getId(),"{\"body\":\"  \"}").andExpect(status().isBadRequest());
        mvc.perform(get("/api/me/activities")).andExpect(status().isUnauthorized());
        chat(teacher,team.getId()).andExpect(status().isForbidden());
        mvc.perform(put("/api/formations/{id}/activity/status",project.getId()).with(user(alice.getEmail()).roles("STUDENT"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"completed\":true}")).andExpect(status().isForbidden());
    }
    @Test void teacherCanCreateOnlyForAssignedUnit() throws Exception {
        create(teacher,unit).andExpect(status().isCreated()).andExpect(jsonPath("$.courseUnitId").value(unit.getId()));
        create(teacher,otherUnit).andExpect(status().isForbidden());
        create(teacher,outsideUnit).andExpect(status().isForbidden());
    }
    @Test void differentTeacherInSameDegreeCannotManageLinkedProject() throws Exception {
        mvc.perform(put("/api/formations/{id}/activity/status",project.getId()).with(user(unrelatedTeacher.getEmail()).roles("TEACHER"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"completed\":true}")).andExpect(status().isForbidden());
    }
    @Test void administratorCannotLinkWrongDegree() throws Exception {
        User admin = users.save(new User("admin"+UUID.randomUUID()+"@test.com","hash",Role.ADMIN));
        create(admin,outsideUnit).andExpect(status().isBadRequest());
    }
}
