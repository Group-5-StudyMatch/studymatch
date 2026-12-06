package upt.group5.studymatch.controller;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import upt.group5.studymatch.model.DevelopmentGoal;
import upt.group5.studymatch.model.Role;
import upt.group5.studymatch.model.Skill;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.model.User;
import upt.group5.studymatch.repository.DevelopmentGoalRepository;
import upt.group5.studymatch.repository.SkillRepository;
import upt.group5.studymatch.repository.StudentRepository;
import upt.group5.studymatch.repository.UserRepository;
import upt.group5.studymatch.security.JwtService;

// calls the goal endpoints through the real security filter chain and jwt filter
@SpringBootTest
@TestPropertySource(properties = {
        "app.security.enabled=true",
        "app.jwt.secret=StudyMatchTestSecretKeyWithAtLeast32Characters"
})
// each test runs in a transaction that is rolled back at the end
@Transactional
class DevelopmentGoalApiTest {

    private static final String PASSWORD = "Secret123!";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DevelopmentGoalRepository goalRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private MockMvc mockMvc;

    @Autowired private upt.group5.studymatch.repository.CourseRepository courses;
    @Autowired private upt.group5.studymatch.repository.CourseUnitRepository units;
    private upt.group5.studymatch.model.CourseUnit teachingUnit;
    private Student student;
    private Student otherStudent;
    private Skill skill;
    private String studentToken;
    private String otherStudentToken;
    private String teacherToken;
    private String adminToken;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        student = studentRepository.saveAndFlush(
                new Student("20268001", "Goal Student", "goal.api1@example.com"));
        otherStudent = studentRepository.saveAndFlush(
                new Student("20268002", "Other Student", "goal.api2@example.com"));
        var course = courses.save(new upt.group5.studymatch.model.Course("Goals course"));
        teachingUnit = units.save(new upt.group5.studymatch.model.CourseUnit("Goals unit", course));
        student.setCourse(course);
        otherStudent.setCourse(course);
        studentRepository.saveAndFlush(student);
        studentRepository.saveAndFlush(otherStudent);
        skill = skillRepository.saveAndFlush(new Skill("Goal API Skill"));
        var catalogue = new java.util.HashSet<Skill>();
        catalogue.add(skill);
        for (int i = 1; i <= 7; i++) catalogue.add(skillRepository.save(new Skill("Goal fixture skill " + i)));
        course.setSkills(catalogue);
        courses.saveAndFlush(course);

        studentToken = tokenFor("goal.api1.user@example.com", Role.STUDENT, student);
        otherStudentToken = tokenFor("goal.api2.user@example.com", Role.STUDENT, otherStudent);
        teacherToken = tokenFor("goal.api.teacher@example.com", Role.TEACHER, null);
        adminToken = tokenFor("goal.api.admin@example.com", Role.ADMIN, null);
    }

    // helpers

    private String tokenFor(String email, Role role, Student linkedStudent) {
        User user = new User(email, passwordEncoder.encode(PASSWORD), role);
        user.setName("Test " + role.name());
        user.setActive(true);
        user.setStudent(linkedStudent);
        if (role == Role.TEACHER) user.setTeachingUnits(java.util.Set.of(teachingUnit));
        user = userRepository.saveAndFlush(user);

        return "Bearer " + jwtService.generateToken(user);
    }

    private ResultActions getGoals(String token, Long studentId) throws Exception {
        return mockMvc.perform(
                get("/api/students/" + studentId + "/goals")
                        .header("Authorization", token));
    }

    private ResultActions createGoal(String token, Long studentId, Object skillId, Object level)
            throws Exception {

        String body = "{\"skillId\":" + skillId + ",\"targetLevel\":" + level + "}";

        return mockMvc.perform(
                post("/api/students/" + studentId + "/goals")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body));
    }

    private ResultActions deleteGoal(String token, Long studentId, Long goalId)
            throws Exception {

        return mockMvc.perform(
                delete("/api/students/" + studentId + "/goals/" + goalId)
                        .header("Authorization", token));
    }

    // reading goals

    @Test
    void shouldReturnEmptyListWhenStudentHasNoGoals() throws Exception {

        getGoals(studentToken, student.getId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturnGoalWithSkillIdSkillNameAndTargetLevel() throws Exception {

        goalRepository.saveAndFlush(new DevelopmentGoal(student, skill, 2));

        getGoals(studentToken, student.getId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].skillId").value(skill.getId()))
                .andExpect(jsonPath("$[0].skillName").value("Goal API Skill"))
                .andExpect(jsonPath("$[0].targetLevel").value(2));
    }

    @Test
    void shouldAllowTeacherAndAdminToReadGoalsOfAnyStudent() throws Exception {

        goalRepository.saveAndFlush(new DevelopmentGoal(student, skill, 2));

        getGoals(teacherToken, student.getId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        getGoals(adminToken, student.getId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldReturn403WhenTeacherReadsGoalsOfUnknownStudent() throws Exception {

        getGoals(teacherToken, 999999L)
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn403WhenStudentReadsGoalsOfAnotherStudent() throws Exception {

        getGoals(otherStudentToken, student.getId())
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn401WhenRequestHasNoToken() throws Exception {

        mockMvc.perform(get("/api/students/" + student.getId() + "/goals"))
                .andExpect(status().isUnauthorized());
    }

    // creating goals

    @Test
    void shouldReturn201AndTheCreatedGoal() throws Exception {

        createGoal(studentToken, student.getId(), skill.getId(), 3)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.skillId").value(skill.getId()))
                .andExpect(jsonPath("$.skillName").value("Goal API Skill"))
                .andExpect(jsonPath("$.targetLevel").value(3));

        getGoals(studentToken, student.getId())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldReturn404WhenSkillDoesNotExist() throws Exception {

        createGoal(studentToken, student.getId(), 999999L, 2)
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenTargetLevelIsOutsideOneToThree() throws Exception {

        createGoal(studentToken, student.getId(), skill.getId(), 4)
                .andExpect(status().isBadRequest());

        createGoal(studentToken, student.getId(), skill.getId(), 0)
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn409WhenGoalForTheSameSkillAlreadyExists() throws Exception {

        createGoal(studentToken, student.getId(), skill.getId(), 2)
                .andExpect(status().isCreated());

        createGoal(studentToken, student.getId(), skill.getId(), 3)
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturn403WhenStudentCreatesGoalForAnotherStudent() throws Exception {

        createGoal(otherStudentToken, student.getId(), skill.getId(), 2)
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn403WhenTeacherOrAdminCreatesGoal() throws Exception {

        createGoal(teacherToken, student.getId(), skill.getId(), 2)
                .andExpect(status().isForbidden());

        createGoal(adminToken, student.getId(), skill.getId(), 2)
                .andExpect(status().isForbidden());
    }

    // deleting goals

    @Test
    void shouldReturn204WhenStudentDeletesOwnGoal() throws Exception {

        DevelopmentGoal goal = goalRepository.saveAndFlush(
                new DevelopmentGoal(student, skill, 2));

        deleteGoal(studentToken, student.getId(), goal.getId())
                .andExpect(status().isNoContent());

        getGoals(studentToken, student.getId())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturn404WhenGoalDoesNotExist() throws Exception {

        deleteGoal(studentToken, student.getId(), 999999L)
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn404WhenGoalBelongsToAnotherStudent() throws Exception {

        // the goal belongs to the other student, but the url uses own student id
        DevelopmentGoal otherGoal = goalRepository.saveAndFlush(
                new DevelopmentGoal(otherStudent, skill, 2));

        deleteGoal(studentToken, student.getId(), otherGoal.getId())
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn403WhenStudentDeletesGoalOfAnotherStudent() throws Exception {

        DevelopmentGoal otherGoal = goalRepository.saveAndFlush(
                new DevelopmentGoal(otherStudent, skill, 2));

        deleteGoal(studentToken, otherStudent.getId(), otherGoal.getId())
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn403WhenTeacherOrAdminDeletesGoal() throws Exception {

        DevelopmentGoal goal = goalRepository.saveAndFlush(
                new DevelopmentGoal(student, skill, 2));

        deleteGoal(teacherToken, student.getId(), goal.getId())
                .andExpect(status().isForbidden());

        deleteGoal(adminToken, student.getId(), goal.getId())
                .andExpect(status().isForbidden());
    }
}