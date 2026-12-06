package upt.group5.studymatch.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import upt.group5.studymatch.model.Role;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.model.User;
import upt.group5.studymatch.repository.StudentRepository;
import upt.group5.studymatch.repository.UserRepository;
import upt.group5.studymatch.security.JwtService;

// load the application context
@SpringBootTest
@AutoConfigureMockMvc

// enable security during the tests
@TestPropertySource(properties = {
    "app.security.enabled=true",
    "app.jwt.secret=StudyMatchTestSecretKeyWithAtLeast32Characters"
})

// revert database changes after each test
@Transactional
class StudentUpdateAuthorizationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    private MockMvc mockMvc;

    private Student student;
    private Student otherStudent;

    private String studentToken;
    private String adminToken;
    private String teacherToken;

    // prepare the test data before each test
    @BeforeEach
    void setUp() {

        // configure mockmvc with the security filter chain
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        // create the student associated with the authenticated account
        student = studentRepository.save(
                new Student(
                        "900001",
                        "Test Student",
                        "a3-auto-student@example.com"
                )
        );

        // create another student to test unauthorized access
        otherStudent = studentRepository.save(
                new Student(
                        "900002",
                        "Other Student",
                        "a3-auto-other@example.com"
                )
        );

        // create accounts with different roles and generate their tokens
        studentToken = createToken(
                "a3-auto-student@example.com",
                Role.STUDENT,
                student
        );

        adminToken = createToken(
                "a3-auto-admin@example.com",
                Role.ADMIN,
                null
        );

        teacherToken = createToken(
                "a3-auto-teacher@example.com",
                Role.TEACHER,
                null
        );
    }

    // create a user account and generate a valid jwt
    private String createToken(
            String email, Role role, Student associatedStudent) {

        User user = new User(
                email,
                "testPasswordHash",
                role
        );

        // associate the account with a student when necessary
        user.setStudent(associatedStudent);
        user.setActive(true);

        // save the user to obtain the generated id
        user = userRepository.save(user);

        return jwtService.generateToken(user);
    }

    // student ownership tests

    // verify that a student can access their own information
    @Test
    void studentCanAccessOwnProfile() throws Exception {

        mockMvc.perform(get("/api/students/" + student.getId())
                .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(student.getId()));
    }

    // prevent students from accessing another student profile
    @Test
    void studentCannotAccessOtherProfile() throws Exception {

        mockMvc.perform(get("/api/students/" + otherStudent.getId())
                .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Access denied"));
    }

    // verify that students can access their own academic records
    @Test
    void studentCanAccessOwnAcademicRecords() throws Exception {

        mockMvc.perform(
                get("/api/students/" + student.getId()
                        + "/academic-records")
                .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk());
    }

    // prevent students from accessing another student academic records
    @Test
    void studentCannotAccessOtherAcademicRecords() throws Exception {

        mockMvc.perform(
                get("/api/students/" + otherStudent.getId()
                        + "/academic-records")
                .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Access denied"));
    }

    // prevent students from accessing another student competencies
    @Test
    void studentCannotAccessOtherCompetencies() throws Exception {

        mockMvc.perform(
                get("/api/students/" + otherStudent.getId()
                        + "/competencies")
                .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Access denied"));
    }

    // prevent students from submitting onboarding for another student
    @Test
    void studentCannotSubmitOtherOnboarding() throws Exception {

        mockMvc.perform(
                post("/api/students/" + otherStudent.getId()
                        + "/onboarding")
                .header("Authorization", "Bearer " + studentToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Access denied"));
    }

    // admin and teacher access tests

    // verify that admins can access any student profile
    @Test
    void adminCanAccessAnyStudent() throws Exception {

        mockMvc.perform(get("/api/students/" + otherStudent.getId())
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    // A teacher without assignments cannot read a student's profile.
    @Test
    void unassignedTeacherCannotAccessStudent() throws Exception {

        mockMvc.perform(get("/api/students/" + otherStudent.getId())
                .header("Authorization", "Bearer " + teacherToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    // prevent admins from submitting student onboarding
    @Test
    void adminCannotSubmitOnboarding() throws Exception {

        mockMvc.perform(
                post("/api/students/" + student.getId()
                        + "/onboarding")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Access denied"));
    }

    // prevent teachers from submitting student onboarding
    @Test
    void teacherCannotSubmitOnboarding() throws Exception {

        mockMvc.perform(
                post("/api/students/" + student.getId()
                        + "/onboarding")
                .header("Authorization", "Bearer " + teacherToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Access denied"));
    }

    // student update tests

    // verify that students can update their own name
    @Test
    void studentCanUpdateOwnName() throws Exception {

        mockMvc.perform(put("/api/students/" + student.getId())
                .header("Authorization", "Bearer " + studentToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Updated Student"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Student"));

        // verify that the changes were saved in the database
        Student updatedStudent = studentRepository
                .findById(student.getId())
                .orElseThrow();

        assertEquals("Updated Student", updatedStudent.getName());

        // verify that protected fields remain unchanged
        assertEquals("900001", updatedStudent.getInstitutionalNumber());
        assertEquals("a3-auto-student@example.com", updatedStudent.getEmail());
    }

    // prevent students from changing their institutional number
    @Test
    void studentCannotUpdateInstitutionalNumber() throws Exception {

        mockMvc.perform(put("/api/students/" + student.getId())
                .header("Authorization", "Bearer " + studentToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Updated Student",
                            "institutionalNumber": "999999"
                        }
                        """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Students can only update their name"));

        // verify that the institutional number was not changed
        Student savedStudent = studentRepository
                .findById(student.getId())
                .orElseThrow();

        assertEquals("900001", savedStudent.getInstitutionalNumber());
        assertEquals("Test Student", savedStudent.getName());
    }

    // prevent students from changing their email
    @Test
    void studentCannotUpdateEmail() throws Exception {

        mockMvc.perform(put("/api/students/" + student.getId())
                .header("Authorization", "Bearer " + studentToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Updated Student",
                            "email": "changed@example.com"
                        }
                        """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Students can only update their name"));

        // verify that the original email was preserved
        Student savedStudent = studentRepository
                .findById(student.getId())
                .orElseThrow();

        assertEquals("a3-auto-student@example.com", savedStudent.getEmail());
        assertEquals("Test Student", savedStudent.getName());
    }

    // prevent students from modifying another student
    @Test
    void studentCannotUpdateOtherStudent() throws Exception {

        mockMvc.perform(put("/api/students/" + otherStudent.getId())
                .header("Authorization", "Bearer " + studentToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Unauthorized Update"
                        }
                        """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Access denied"));

        // verify that the other student was not modified
        Student savedStudent = studentRepository
                .findById(otherStudent.getId())
                .orElseThrow();

        assertEquals("Other Student", savedStudent.getName());
    }

    // prevent students from submitting an empty name
    @Test
    void studentCannotUpdateWithEmptyName() throws Exception {

        mockMvc.perform(put("/api/students/" + student.getId())
                .header("Authorization", "Bearer " + studentToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": ""
                        }
                        """))
                .andExpect(status().isBadRequest());
    }

    // prevent students from modifying unauthorized fields
    @Test
    void studentCannotUpdateRole() throws Exception {

        mockMvc.perform(put("/api/students/" + student.getId())
                .header("Authorization", "Bearer " + studentToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Updated Student",
                            "role": "ADMIN"
                        }
                        """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Students can only update their name"));
    }

    // verify that admins can update all supported student fields
    @Test
    void adminCanUpdateStudent() throws Exception {

        mockMvc.perform(put("/api/students/" + student.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "institutionalNumber": "900003",
                            "name": "Admin Updated Student",
                            "email": "updated@example.com"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name")
                        .value("Admin Updated Student"))
                .andExpect(jsonPath("$.institutionalNumber")
                        .value("900003"))
                .andExpect(jsonPath("$.email")
                        .value("updated@example.com"));
    }

    // prevent teachers from updating student information
    @Test
    void teacherCannotUpdateStudent() throws Exception {

        mockMvc.perform(put("/api/students/" + student.getId())
                .header("Authorization", "Bearer " + teacherToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Unauthorized Update"
                        }
                        """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Access denied"));
    }

    // prevent unauthenticated users from updating students
    @Test
    void unauthenticatedUserCannotUpdateStudent() throws Exception {

        mockMvc.perform(put("/api/students/" + student.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Unauthorized Update"
                        }
                        """))
                .andExpect(status().isUnauthorized());
    }
}
