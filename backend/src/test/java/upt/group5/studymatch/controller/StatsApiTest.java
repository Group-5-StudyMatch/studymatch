package upt.group5.studymatch.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.jayway.jsonpath.JsonPath;

import upt.group5.studymatch.model.Role;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.model.User;
import upt.group5.studymatch.repository.StudentRepository;
import upt.group5.studymatch.repository.UserRepository;
import upt.group5.studymatch.security.JwtService;

// calls the stats endpoint through the real security filter chain and jwt filter
@SpringBootTest
@TestPropertySource(properties = {
        "app.security.enabled=true",
        "app.jwt.secret=StudyMatchTestSecretKeyWithAtLeast32Characters"
})
// each test runs in a transaction that is rolled back at the end
@Transactional
class StatsApiTest {

    private static final String PASSWORD = "Secret123!";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private MockMvc mockMvc;

    private String adminToken;
    private String teacherToken;
    private String studentToken;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        Student student = studentRepository.saveAndFlush(
                new Student("20267001", "Stats Student", "stats.api@example.com"));

        adminToken = tokenFor("stats.admin@example.com", Role.ADMIN, null);
        teacherToken = tokenFor("stats.teacher@example.com", Role.TEACHER, null);
        studentToken = tokenFor("stats.student@example.com", Role.STUDENT, student);
    }

    private String tokenFor(String email, Role role, Student linkedStudent) {
        User user = new User(email, passwordEncoder.encode(PASSWORD), role);
        user.setName("Test " + role.name());
        user.setActive(true);
        user.setStudent(linkedStudent);
        user = userRepository.saveAndFlush(user);

        return "Bearer " + jwtService.generateToken(user);
    }

    @Test
    void shouldReturnAllStatisticsToAdmin() throws Exception {

        mockMvc.perform(get("/api/stats").header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStudents").isNumber())
                .andExpect(jsonPath("$.studentsWithAcademicRecords").isNumber())
                .andExpect(jsonPath("$.studentsWithCompletedSelfAssessment").isNumber())
                .andExpect(jsonPath("$.eligibleStudents").isNumber())
                .andExpect(jsonPath("$.studentsWithMissingInformation").isNumber())
                .andExpect(jsonPath("$.totalFormations").isNumber())
                .andExpect(jsonPath("$.totalStudyGroups").isNumber());
    }

    @Test
    void shouldAllowTeacher() throws Exception {

        mockMvc.perform(get("/api/stats").header("Authorization", teacherToken))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn403ForStudent() throws Exception {

        mockMvc.perform(get("/api/stats").header("Authorization", studentToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn401WhenRequestHasNoToken() throws Exception {

        mockMvc.perform(get("/api/stats"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReflectTheCurrentDatabaseState() throws Exception {

        String before = mockMvc
                .perform(get("/api/stats").header("Authorization", adminToken))
                .andReturn().getResponse().getContentAsString();

        studentRepository.saveAndFlush(
                new Student("20267002", "New Student", "stats.new@example.com"));

        String after = mockMvc
                .perform(get("/api/stats").header("Authorization", adminToken))
                .andReturn().getResponse().getContentAsString();

        Number totalBefore = JsonPath.read(before, "$.totalStudents");
        Number totalAfter = JsonPath.read(after, "$.totalStudents");

        assertEquals(totalBefore.longValue() + 1, totalAfter.longValue());
    }
}