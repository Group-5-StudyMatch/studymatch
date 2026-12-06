package upt.group5.studymatch.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

// load the spring boot application context for integration tests
@SpringBootTest
@AutoConfigureMockMvc

// enable security during the tests
@TestPropertySource(properties = "app.security.enabled=true")
class RoleAuthorizationTest {

    @Autowired
    private WebApplicationContext context;

    // used to simulate http requests without starting the server
    private MockMvc mockMvc;

    // configure mockmvc before each test
    @BeforeEach
    void setUp() {

        // use the application context and apply the security filter chain
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    // public endpoints

    // verify that the health endpoint does not require authentication
    @Test
    void shouldAllowHealthWithoutAuthentication() throws Exception {

        // send a request without a jwt
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());
    }

    // verify that the status endpoint is also public
    @Test
    void shouldAllowStatusWithoutAuthentication() throws Exception {

        mockMvc.perform(get("/api/status"))
                .andExpect(status().isOk());
    }

    // unauthenticated requests

    // prevent unauthenticated users from listing students
    @Test
    void shouldRejectStudentsWithoutAuthentication() throws Exception {

        // expect 401 because no authenticated user was provided
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isUnauthorized());
    }

    // prevent unauthenticated users from listing courses
    @Test
    void shouldRejectCoursesWithoutAuthentication() throws Exception {

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isUnauthorized());
    }

    // admin permissions

    // verify that admins can access the student list
    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanListStudents() throws Exception {

        // withmockuser simulates an authenticated admin
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk());
    }

    // verify that admins can consult all courses
    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanListCourses() throws Exception {

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk());
    }

    // verify that admins can consult all course units
    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanListCourseUnits() throws Exception {

        mockMvc.perform(get("/api/course-units"))
                .andExpect(status().isOk());
    }

    // verify that admins can access the skills catalog
    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanListSkills() throws Exception {

        mockMvc.perform(get("/api/skills"))
                .andExpect(status().isOk());
    }

    // teacher permissions

    // verify that teachers can consult the student list
    @Test
    @WithMockUser(roles = "TEACHER")
    void teacherCanListStudents() throws Exception {

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk());
    }

    // verify that teachers can consult courses
    @Test
    @WithMockUser(roles = "TEACHER")
    void teacherCanListCourses() throws Exception {

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk());
    }

    // verify that teachers can consult course units
    @Test
    @WithMockUser(roles = "TEACHER")
    void teacherCanListCourseUnits() throws Exception {

        mockMvc.perform(get("/api/course-units"))
                .andExpect(status().isOk());
    }

    // verify that teachers can access the skills catalog
    @Test
    @WithMockUser(roles = "TEACHER")
    void teacherCanListSkills() throws Exception {

        mockMvc.perform(get("/api/skills"))
                .andExpect(status().isOk());
    }

    // prevent teachers from creating students
    @Test
    @WithMockUser(roles = "TEACHER")
    void teacherCannotCreateStudents() throws Exception {

        // only admins have permission to create students
        mockMvc.perform(post("/api/students"))
                .andExpect(status().isForbidden());
    }

    // prevent teachers from creating new courses
    @Test
    @WithMockUser(roles = "TEACHER")
    void teacherCannotCreateCourses() throws Exception {

        mockMvc.perform(post("/api/courses"))
                .andExpect(status().isForbidden());
    }

    // prevent teachers from creating course units
    @Test
    @WithMockUser(roles = "TEACHER")
    void teacherCannotCreateCourseUnits() throws Exception {

        mockMvc.perform(post("/api/course-units"))
                .andExpect(status().isForbidden());
    }

    // prevent teachers without assignments from adding academic records
    @Test
    @WithMockUser(roles = "TEACHER")
    void unassignedTeacherCannotCreateAcademicRecords() throws Exception {

        // this mock teacher has no academic assignment
        mockMvc.perform(
                post("/api/students/1/academic-records")
        ).andExpect(status().isForbidden());
    }

    // prevent teachers from associating skills with course units
    @Test
    @WithMockUser(roles = "TEACHER")
    void teacherCannotAssociateSkills() throws Exception {

        mockMvc.perform(
                post("/api/course-units/1/skills")
        ).andExpect(status().isForbidden());
    }

    // prevent teachers from updating student information
    @Test
    @WithMockUser(roles = "TEACHER")
    void teacherCannotUpdateStudents() throws Exception {

        // teachers can consult student information but cannot update it
        mockMvc.perform(put("/api/students/1"))
                .andExpect(status().isForbidden());
    }

    // student permissions

    // verify that students can access the general skills catalog
    @Test
    @WithMockUser(roles = "STUDENT")
    void studentCanListSkills() throws Exception {

        // all authenticated roles can access this endpoint
        mockMvc.perform(get("/api/skills"))
                .andExpect(status().isOk());
    }

    // prevent students from consulting the complete student list
    @Test
    @WithMockUser(roles = "STUDENT")
    void studentCannotListStudents() throws Exception {

        // students can only access their own student information
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isForbidden());
    }

    // prevent students from creating other student records
    @Test
    @WithMockUser(roles = "STUDENT")
    void studentCannotCreateStudents() throws Exception {

        mockMvc.perform(post("/api/students"))
                .andExpect(status().isForbidden());
    }

    // prevent students from accessing the course list
    @Test
    @WithMockUser(roles = "STUDENT")
    void studentCannotListCourses() throws Exception {

        // only admins and teachers can access this endpoint
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isForbidden());
    }

    // prevent students from creating courses
    @Test
    @WithMockUser(roles = "STUDENT")
    void studentCannotCreateCourses() throws Exception {

        mockMvc.perform(post("/api/courses"))
                .andExpect(status().isForbidden());
    }

    // prevent students from consulting the course unit list
    @Test
    @WithMockUser(roles = "STUDENT")
    void studentCannotListCourseUnits() throws Exception {

        mockMvc.perform(get("/api/course-units"))
                .andExpect(status().isForbidden());
    }

    // prevent students from creating course units
    @Test
    @WithMockUser(roles = "STUDENT")
    void studentCannotCreateCourseUnits() throws Exception {

        mockMvc.perform(post("/api/course-units"))
                .andExpect(status().isForbidden());
    }

    // prevent students from consulting skills associated with course units
    @Test
    @WithMockUser(roles = "STUDENT")
    void studentCannotListCourseUnitSkills() throws Exception {

        // the general skills catalog and course unit skills have different permissions
        mockMvc.perform(
                get("/api/course-units/1/skills")
        ).andExpect(status().isForbidden());
    }

    // prevent students from associating skills with course units
    @Test
    @WithMockUser(roles = "STUDENT")
    void studentCannotAssociateSkills() throws Exception {

        mockMvc.perform(
                post("/api/course-units/1/skills")
        ).andExpect(status().isForbidden());
    }

    // prevent students from creating academic records
    @Test
    @WithMockUser(roles = "STUDENT")
    void studentCannotCreateAcademicRecords() throws Exception {

        // students cannot add their own grades or academic records
        mockMvc.perform(
                post("/api/students/1/academic-records")
        ).andExpect(status().isForbidden());
    }

    // forbidden response validation

    // verify that forbidden requests return an error message
    @Test
    @WithMockUser(roles = "STUDENT")
    void forbiddenResponseShouldContainMessage() throws Exception {

        // attempt to access an endpoint without the required role
        mockMvc.perform(get("/api/students"))

                // verify the http status code
                .andExpect(status().isForbidden())

                // verify the status and message inside the json response
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Access denied"));
    }
}
