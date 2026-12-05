package upt.group5.studymatch.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.jayway.jsonpath.JsonPath;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import upt.group5.studymatch.model.Course;
import upt.group5.studymatch.model.CourseUnit;
import upt.group5.studymatch.model.Role;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.model.User;
import upt.group5.studymatch.repository.CourseRepository;
import upt.group5.studymatch.repository.CourseUnitRepository;
import upt.group5.studymatch.repository.StudentRepository;
import upt.group5.studymatch.repository.UserRepository;

// tests the whole authentication flow: login, token validation and role checks
// every request goes through the real security filter chain and the real jwt filter
@SpringBootTest
@TestPropertySource(properties = {
        "app.security.enabled=true",
        "app.jwt.secret=" + AuthenticationFlowTest.SECRET
})
// each test runs in a transaction that is rolled back at the end
@Transactional
class AuthenticationFlowTest {

    static final String SECRET = "StudyMatchTestSecretKeyWithAtLeast32Characters";
    private static final String PASSWORD = "Secret123!";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CourseUnitRepository courseUnitRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        // apply the security filter chain so that 401 and 403 are really produced
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    // helpers

    private Student saveStudent(String institutionalNumber, String email) {
        return studentRepository.saveAndFlush(
                new Student(institutionalNumber, "Student " + institutionalNumber, email)
        );
    }

    private User saveUser(String email, Role role, boolean active, Student student) {
        User user = new User(email, passwordEncoder.encode(PASSWORD), role);
        user.setName("Test " + role.name());
        user.setActive(active);
        user.setStudent(student);
        return userRepository.saveAndFlush(user);
    }

    private User saveUser(String email, Role role) {
        return saveUser(email, role, true, null);
    }

    // header value with a valid token of the given user
    private String bearer(User user) {
        return "Bearer " + jwtService.generateToken(user);
    }

    // build a token signed with the real secret and a custom validity period
    private String tokenValidBetween(User user, Instant issuedAt, Instant expiration) {
        return Jwts.builder()
                .subject(user.getId().toString())
                .claim("role", user.getRole().name())
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(expiration))
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }

    private ResultActions login(String email, String password) throws Exception {
        String body = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";

        return mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
        );
    }

    private ResultActions addAcademicRecord(String authorization, Long studentId, Long courseUnitId)
            throws Exception {

        String body = "{\"courseUnitId\":" + courseUnitId
                + ",\"assessmentName\":\"Teste 1\",\"grade\":15}";

        return mockMvc.perform(
                post("/api/students/" + studentId + "/academic-records")
                        .header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
        );
    }

    private CourseUnit saveCourseUnit() {
        Course course = courseRepository.saveAndFlush(new Course("Test course"));
        return courseUnitRepository.saveAndFlush(new CourseUnit("Test unit", course));
    }

    // login

    @Test
    void shouldReturnTokenContainingRoleWhenCredentialsAreCorrect() throws Exception {

        User admin = saveUser("admin-flow@test.com", Role.ADMIN);

        MvcResult result = login("admin-flow@test.com", PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn();

        // the token returned by the login must be valid and carry the user id and the role
        String token = JsonPath.read(result.getResponse().getContentAsString(), "$.token");
        Claims claims = jwtService.validateToken(token);

        assertEquals("ADMIN", claims.get("role", String.class));
        assertEquals(admin.getId().toString(), claims.getSubject());
    }

    @Test
    void shouldRejectLoginWithWrongPassword() throws Exception {

        saveUser("wrong-password@test.com", Role.ADMIN);

        login("wrong-password@test.com", "NotThePassword1!")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void shouldGiveSameOutcomeForUnknownEmailAndWrongPassword() throws Exception {

        saveUser("known@test.com", Role.ADMIN);

        // the response must not reveal whether the email exists
        String unknownEmail = login("nobody@test.com", PASSWORD)
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();

        String wrongPassword = login("known@test.com", "NotThePassword1!")
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();

        assertEquals(unknownEmail, wrongPassword);
    }

    @Test
    void shouldRejectLoginOfInactiveUser() throws Exception {

        saveUser("inactive@test.com", Role.ADMIN, false, null);

        // the password is correct, but the account is disabled
        login("inactive@test.com", PASSWORD)
                .andExpect(status().isUnauthorized());
    }

    // token validation

    @Test
    void shouldReturnCurrentUserWhenTokenIsValid() throws Exception {

        User admin = saveUser("me@test.com", Role.ADMIN);

        mockMvc.perform(get("/api/auth/me").header("Authorization", bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void shouldRejectRequestWithExpiredToken() throws Exception {

        User admin = saveUser("expired@test.com", Role.ADMIN);

        // issued two hours ago and expired one hour ago
        String expired = tokenValidBetween(
                admin,
                Instant.now().minusSeconds(7200),
                Instant.now().minusSeconds(3600)
        );

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + expired))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectRequestWithModifiedTokenSignature() throws Exception {

        User admin = saveUser("tampered@test.com", Role.ADMIN);

        String token = jwtService.generateToken(admin);
        int lastDot = token.lastIndexOf('.');
        String signature = token.substring(lastDot + 1);

        // change the first character of the signature
        char first = signature.charAt(0);
        char changed = first == 'A' ? 'B' : 'A';
        String tampered = token.substring(0, lastDot + 1) + changed + signature.substring(1);

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + tampered))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectTokenOfUserThatNoLongerExists() throws Exception {

        User admin = saveUser("deleted@test.com", Role.ADMIN);
        String authorization = bearer(admin);

        // the token is still correctly signed, but its user was deleted
        userRepository.delete(admin);
        userRepository.flush();

        mockMvc.perform(get("/api/auth/me").header("Authorization", authorization))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectTokenOfUserThatWasDeactivated() throws Exception {

        User admin = saveUser("deactivated@test.com", Role.ADMIN);
        String authorization = bearer(admin);

        // the token was issued while the account was active
        admin.setActive(false);
        userRepository.saveAndFlush(admin);

        mockMvc.perform(get("/api/auth/me").header("Authorization", authorization))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn401WhenRequestHasNoToken() throws Exception {

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isUnauthorized());
    }

    // authorization by role

    @Test
    void shouldReturn403WhenStudentCallsAdminEndpoint() throws Exception {

        Student student = saveStudent("S-100", "s100@test.com");
        User studentUser = saveUser("student-100@test.com", Role.STUDENT, true, student);

        mockMvc.perform(get("/api/users").header("Authorization", bearer(studentUser)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn403WhenStudentReadsAnotherStudentsCompetencies() throws Exception {

        Student student = saveStudent("S-200", "s200@test.com");
        Student other = saveStudent("S-201", "s201@test.com");
        User studentUser = saveUser("student-200@test.com", Role.STUDENT, true, student);

        mockMvc.perform(
                get("/api/students/" + other.getId() + "/competencies")
                        .header("Authorization", bearer(studentUser)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowStudentToReadOwnCompetencies() throws Exception {

        Student student = saveStudent("S-300", "s300@test.com");
        User studentUser = saveUser("student-300@test.com", Role.STUDENT, true, student);

        mockMvc.perform(
                get("/api/students/" + student.getId() + "/competencies")
                        .header("Authorization", bearer(studentUser)))
                .andExpect(status().isOk());
    }

    @Test
    void shouldAllowAdminToAddAcademicRecord() throws Exception {

        User admin = saveUser("admin-record@test.com", Role.ADMIN);
        Student student = saveStudent("S-400", "s400@test.com");
        CourseUnit courseUnit = saveCourseUnit();

        addAcademicRecord(bearer(admin), student.getId(), courseUnit.getId())
                .andExpect(status().isCreated());
    }

    // only ADMIN can add academic records (see docs/auth.md)
    @Test
    void shouldReturn403WhenTeacherAddsAcademicRecord() throws Exception {

        User teacher = saveUser("teacher-record@test.com", Role.TEACHER);
        Student student = saveStudent("S-500", "s500@test.com");
        CourseUnit courseUnit = saveCourseUnit();

        addAcademicRecord(bearer(teacher), student.getId(), courseUnit.getId())
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn403WhenStudentAddsAcademicRecord() throws Exception {

        Student student = saveStudent("S-600", "s600@test.com");
        User studentUser = saveUser("student-600@test.com", Role.STUDENT, true, student);
        CourseUnit courseUnit = saveCourseUnit();

        // not even for his own record
        addAcademicRecord(bearer(studentUser), student.getId(), courseUnit.getId())
                .andExpect(status().isForbidden());
    }

    // admins can list the user accounts (/api/users is admin only)
    @Test
    void shouldAllowAdminToListUsers() throws Exception {

        User admin = saveUser("admin-list@test.com", Role.ADMIN);

        mockMvc.perform(get("/api/users").header("Authorization", bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}