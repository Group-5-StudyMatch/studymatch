package upt.group5.studymatch.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import upt.group5.studymatch.model.Formation;
import upt.group5.studymatch.model.FormationStrategy;
import upt.group5.studymatch.model.GroupMember;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.model.StudentCompetencyVector;
import upt.group5.studymatch.model.StudyGroup;
import upt.group5.studymatch.repository.FormationRepository;
import upt.group5.studymatch.repository.GroupMemberRepository;
import upt.group5.studymatch.repository.StudentRepository;
import upt.group5.studymatch.repository.StudyGroupRepository;
import upt.group5.studymatch.service.StudentCompetencyVectorService;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "app.security.enabled=true")
@Transactional
class GroupAdjustmentApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FormationRepository formationRepository;

    @Autowired
    private StudyGroupRepository studyGroupRepository;

    @Autowired
    private GroupMemberRepository groupMemberRepository;

    @Autowired
    private StudentRepository studentRepository;

    @MockitoBean
    private StudentCompetencyVectorService vectorService;

    @Autowired private upt.group5.studymatch.repository.CourseRepository courses;
    @Autowired private upt.group5.studymatch.repository.CourseUnitRepository units;
    @Autowired private upt.group5.studymatch.repository.UserRepository users;
    private upt.group5.studymatch.model.Course course;
    private String teacherEmail;
    private Formation formation;

    @BeforeEach
    void setUp() {

        course = courses.save(new upt.group5.studymatch.model.Course("Adjustment course"));
        var unit = units.save(new upt.group5.studymatch.model.CourseUnit("Adjustment unit", course));
        teacherEmail = "teacher-" + UUID.randomUUID() + "@test.com";
        var teacher = new upt.group5.studymatch.model.User(teacherEmail, "hash", upt.group5.studymatch.model.Role.TEACHER);
        teacher.setTeachingUnits(Set.of(unit));
        users.save(teacher);
        // competency vectors are generated from the student id
        when(vectorService.buildVector(anyLong())).thenAnswer(invocation -> {
            long id = invocation.getArgument(0);

            List<Double> scores = new ArrayList<>();
            List<StudentCompetencyVector.SkillIdentity> skills = new ArrayList<>();

            for (int k = 0; k < 8; k++) {
                scores.add(((id * 3 + k) % 10) / 10.0);
                skills.add(new StudentCompetencyVector.SkillIdentity(
                        (long) k + 1, "Skill " + (k + 1)));
            }

            return new StudentCompetencyVector(id, scores, skills);
        });

        formation = formationRepository.save(
                new Formation("Adjustment test", FormationStrategy.COMPLEMENTARY, null));
    }

    // ---------- helpers ----------

    private RequestPostProcessor teacher() {
        return user(teacherEmail).roles("TEACHER");
    }

    private List<Student> newStudents(int count) {

        List<Student> students = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            String identifier = UUID.randomUUID()
                    .toString().replace("-", "").substring(0, 8);

            var student = new Student(identifier, "Student " + identifier, identifier + "@test.com");
            student.setCourse(course);
            students.add(studentRepository.save(student));
        }

        return students;
    }

    private StudyGroup newGroup(Formation owner, int number, List<Student> members) {

        StudyGroup group = studyGroupRepository.save(
                new StudyGroup(owner, number, new BigDecimal("0.5000")));

        for (Student student : members) {
            groupMemberRepository.save(new GroupMember(group, student));
        }

        return group;
    }

    private Set<Long> membersOf(StudyGroup group) {

        Set<Long> ids = new HashSet<>();

        for (GroupMember member : groupMemberRepository
                .findByGroupIdOrderByStudentIdAsc(group.getId())) {
            ids.add(member.getStudent().getId());
        }

        return ids;
    }

    private void assertNoDuplicateAssignments() {

        List<GroupMember> members = groupMemberRepository
                .findByFormationIdOrderByStudentIdAsc(formation.getId());

        Set<Long> studentIds = new HashSet<>();

        for (GroupMember member : members) {
            assertTrue(studentIds.add(member.getStudent().getId()),
                    "A student is assigned twice");
        }
    }

    private String moveBody(Long studentId, Long fromGroupId, Long toGroupId) {
        return String.format(
                "{\"studentId\":%d,\"fromGroupId\":%d,\"toGroupId\":%d}",
                studentId, fromGroupId, toGroupId);
    }

    private String swapBody(Long firstId, Long secondId) {
        return String.format(
                "{\"firstStudentId\":%d,\"secondStudentId\":%d}", firstId, secondId);
    }

    private ResultActions move(
            long formationId, String body, RequestPostProcessor who) throws Exception {

        return mockMvc.perform(post("/api/formations/{id}/groups/move", formationId)
                .with(who)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions swap(
            long formationId, String body, RequestPostProcessor who) throws Exception {

        return mockMvc.perform(post("/api/formations/{id}/groups/swap", formationId)
                .with(who)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    // ---------- move ----------

    @Test
    void moveStudentUpdatesGroupsScoresAndExplanations() throws Exception {

        List<Student> five = newStudents(5);
        List<Student> four = newStudents(4);
        StudyGroup big = newGroup(formation, 1, five);
        StudyGroup small = newGroup(formation, 2, four);
        Long movedId = five.get(0).getId();

        move(formation.getId(), moveBody(movedId, big.getId(), small.getId()), teacher())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.formationId").value(formation.getId()))
                .andExpect(jsonPath("$.groups.length()").value(2))
                .andExpect(jsonPath("$.groups[0].studentIds.length()").value(4))
                .andExpect(jsonPath("$.groups[1].studentIds.length()").value(5))
                .andExpect(jsonPath("$.groups[0].score").isNumber())
                .andExpect(jsonPath("$.groups[0].explanation.competencies.length()")
                        .value(8))
                .andExpect(jsonPath("$.groups[1].explanation.summary").exists());

        assertEquals(4, membersOf(big).size());
        assertEquals(5, membersOf(small).size());
        assertTrue(membersOf(small).contains(movedId));
        assertNoDuplicateAssignments();

        // the stored score was recalculated
        BigDecimal bigScore = studyGroupRepository.findById(big.getId())
                .orElseThrow().getScore();
        assertNotNull(bigScore);
    }

    @Test
    void moveStudentIsAllowedForAdmin() throws Exception {

        List<Student> five = newStudents(5);
        StudyGroup big = newGroup(formation, 1, five);
        StudyGroup small = newGroup(formation, 2, newStudents(4));

        move(formation.getId(),
                moveBody(five.get(0).getId(), big.getId(), small.getId()),
                user("admin@test.com").roles("ADMIN"))
                .andExpect(status().isOk());
    }

    @Test
    void moveStudentIsForbiddenForStudents() throws Exception {

        List<Student> five = newStudents(5);
        StudyGroup big = newGroup(formation, 1, five);
        StudyGroup small = newGroup(formation, 2, newStudents(4));

        move(formation.getId(),
                moveBody(five.get(0).getId(), big.getId(), small.getId()),
                user("student@test.com").roles("STUDENT"))
                .andExpect(status().isForbidden());

        assertEquals(5, membersOf(big).size());
    }

    @Test
    void moveStudentOutOfAGroupOfFourIsRejected() throws Exception {

        List<Student> four = newStudents(4);
        StudyGroup small = newGroup(formation, 1, four);
        StudyGroup other = newGroup(formation, 2, newStudents(4));

        move(formation.getId(),
                moveBody(four.get(0).getId(), small.getId(), other.getId()), teacher())
                .andExpect(status().isConflict());

        assertEquals(4, membersOf(small).size());
        assertEquals(4, membersOf(other).size());
    }

    @Test
    void moveStudentIntoAGroupOfFiveIsRejected() throws Exception {

        List<Student> five = newStudents(5);
        StudyGroup first = newGroup(formation, 1, five);
        StudyGroup second = newGroup(formation, 2, newStudents(5));

        move(formation.getId(),
                moveBody(five.get(0).getId(), first.getId(), second.getId()), teacher())
                .andExpect(status().isConflict());

        assertEquals(5, membersOf(first).size());
        assertEquals(5, membersOf(second).size());
    }

    @Test
    void moveStudentToTheSameGroupIsRejected() throws Exception {

        List<Student> five = newStudents(5);
        StudyGroup group = newGroup(formation, 1, five);

        move(formation.getId(),
                moveBody(five.get(0).getId(), group.getId(), group.getId()), teacher())
                .andExpect(status().isBadRequest());
    }

    @Test
    void moveStudentWhoIsNotInTheSourceGroupIsRejected() throws Exception {

        StudyGroup first = newGroup(formation, 1, newStudents(5));
        List<Student> four = newStudents(4);
        StudyGroup second = newGroup(formation, 2, four);

        move(formation.getId(),
                moveBody(four.get(0).getId(), first.getId(), second.getId()), teacher())
                .andExpect(status().isBadRequest());

        assertEquals(4, membersOf(second).size());
        assertNoDuplicateAssignments();
    }

    @Test
    void moveWithGroupOfAnotherFormationIsRejected() throws Exception {

        List<Student> five = newStudents(5);
        StudyGroup group = newGroup(formation, 1, five);

        Formation otherFormation = formationRepository.save(
                new Formation("Other", FormationStrategy.SIMILAR, null));
        StudyGroup foreign = newGroup(otherFormation, 1, newStudents(4));

        move(formation.getId(),
                moveBody(five.get(0).getId(), group.getId(), foreign.getId()), teacher())
                .andExpect(status().isBadRequest());

        assertEquals(5, membersOf(group).size());
        assertEquals(4, membersOf(foreign).size());
    }

    @Test
    void moveWithUnknownFormationGroupOrStudentReturnsNotFound() throws Exception {

        List<Student> five = newStudents(5);
        StudyGroup group = newGroup(formation, 1, five);
        StudyGroup other = newGroup(formation, 2, newStudents(4));

        // unknown formation
        move(999999L,
                moveBody(five.get(0).getId(), group.getId(), other.getId()), teacher())
                .andExpect(status().isNotFound());

        // unknown target group
        move(formation.getId(),
                moveBody(five.get(0).getId(), group.getId(), 999999L), teacher())
                .andExpect(status().isNotFound());

        // unknown student
        move(formation.getId(),
                moveBody(999999L, group.getId(), other.getId()), teacher())
                .andExpect(status().isNotFound());

        assertEquals(5, membersOf(group).size());
        assertEquals(4, membersOf(other).size());
    }

    @Test
    void moveWithMissingFieldsIsRejected() throws Exception {

        move(formation.getId(), "{\"studentId\":1}", teacher())
                .andExpect(status().isBadRequest());
    }

    // ---------- swap ----------

    @Test
    void swapStudentsExchangesTheirGroups() throws Exception {

        List<Student> five = newStudents(5);
        List<Student> four = newStudents(4);
        StudyGroup first = newGroup(formation, 1, five);
        StudyGroup second = newGroup(formation, 2, four);
        Long firstId = five.get(0).getId();
        Long secondId = four.get(0).getId();

        swap(formation.getId(), swapBody(firstId, secondId), teacher())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groups.length()").value(2))
                .andExpect(jsonPath("$.groups[0].studentIds.length()").value(5))
                .andExpect(jsonPath("$.groups[1].studentIds.length()").value(4))
                .andExpect(jsonPath("$.groups[0].explanation.competencies.length()")
                        .value(8))
                .andExpect(jsonPath("$.groups[1].score").isNumber());

        assertTrue(membersOf(first).contains(secondId));
        assertTrue(membersOf(second).contains(firstId));
        assertEquals(5, membersOf(first).size());
        assertEquals(4, membersOf(second).size());
        assertNoDuplicateAssignments();
    }

    @Test
    void swapStudentsFromTheSameGroupIsRejected() throws Exception {

        List<Student> five = newStudents(5);
        StudyGroup group = newGroup(formation, 1, five);
        newGroup(formation, 2, newStudents(4));

        swap(formation.getId(),
                swapBody(five.get(0).getId(), five.get(1).getId()), teacher())
                .andExpect(status().isBadRequest());

        assertEquals(5, membersOf(group).size());
    }

    @Test
    void swapTheSameStudentWithItselfIsRejected() throws Exception {

        List<Student> five = newStudents(5);
        newGroup(formation, 1, five);

        swap(formation.getId(),
                swapBody(five.get(0).getId(), five.get(0).getId()), teacher())
                .andExpect(status().isBadRequest());
    }

    @Test
    void swapWithStudentOfAnotherFormationIsRejected() throws Exception {

        List<Student> five = newStudents(5);
        StudyGroup group = newGroup(formation, 1, five);

        Formation otherFormation = formationRepository.save(
                new Formation("Other", FormationStrategy.SIMILAR, null));
        List<Student> foreignStudents = newStudents(4);
        StudyGroup foreign = newGroup(otherFormation, 1, foreignStudents);

        swap(formation.getId(),
                swapBody(five.get(0).getId(), foreignStudents.get(0).getId()), teacher())
                .andExpect(status().isBadRequest());

        assertTrue(membersOf(group).contains(five.get(0).getId()));
        assertTrue(membersOf(foreign).contains(foreignStudents.get(0).getId()));
    }

    @Test
    void swapWithUnknownStudentOrFormationReturnsNotFound() throws Exception {

        List<Student> five = newStudents(5);
        newGroup(formation, 1, five);

        swap(formation.getId(), swapBody(five.get(0).getId(), 999999L), teacher())
                .andExpect(status().isNotFound());

        swap(999999L, swapBody(five.get(0).getId(), five.get(1).getId()), teacher())
                .andExpect(status().isNotFound());
    }

    @Test
    void swapIsForbiddenForStudents() throws Exception {

        List<Student> five = newStudents(5);
        List<Student> four = newStudents(4);
        newGroup(formation, 1, five);
        newGroup(formation, 2, four);

        swap(formation.getId(),
                swapBody(five.get(0).getId(), four.get(0).getId()),
                user("student@test.com").roles("STUDENT"))
                .andExpect(status().isForbidden());
    }
}