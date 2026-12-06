package upt.group5.studymatch.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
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
import org.springframework.transaction.annotation.Transactional;
import upt.group5.studymatch.model.*;
import upt.group5.studymatch.repository.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {"app.security.enabled=true", "app.jwt.secret=StudyMatchTestSecretKeyWithAtLeast32Characters"})
@Transactional
class AcademicScopeApiTest {
    @Autowired MockMvc mvc;
    @Autowired StudentRepository students;
    @Autowired UserRepository users;
    @Autowired CourseRepository courses;
    @Autowired CourseUnitRepository units;
    Student inside, outside;
    CourseUnit assigned, other;
    User teacher;
    @BeforeEach void setup() {
        var c1 = courses.save(new Course("Scope A"));
        var c2 = courses.save(new Course("Scope B"));
        assigned = units.save(new CourseUnit("Assigned unit", c1));
        other = units.save(new CourseUnit("Other unit", c1));
        String key = UUID.randomUUID().toString();
        inside = new Student("A"+key, "Inside", "inside"+key+"@test.com"); inside.setCourse(c1); inside = students.save(inside);
        outside = new Student("B"+key, "Outside", "outside"+key+"@test.com"); outside.setCourse(c2); outside = students.save(outside);
        teacher = new User("teacher"+key+"@test.com", "hash", Role.TEACHER);
        teacher.setTeachingUnits(Set.of(assigned)); teacher = users.save(teacher);
    }
    private String grade(Long id) { return "{\"courseUnitId\":"+id+",\"assessmentName\":\"Test 1\",\"grade\":17}"; }
    @Test void teacherCanGradeAssignedUnitOnly() throws Exception {
        mvc.perform(post("/api/students/{id}/academic-records", inside.getId()).with(user(teacher.getEmail()).roles("TEACHER"))
            .contentType(MediaType.APPLICATION_JSON).content(grade(assigned.getId()))).andExpect(status().isCreated());
        mvc.perform(post("/api/students/{id}/academic-records", inside.getId()).with(user(teacher.getEmail()).roles("TEACHER"))
            .contentType(MediaType.APPLICATION_JSON).content(grade(other.getId()))).andExpect(status().isForbidden());
        mvc.perform(post("/api/students/{id}/academic-records", outside.getId()).with(user(teacher.getEmail()).roles("TEACHER"))
            .contentType(MediaType.APPLICATION_JSON).content(grade(assigned.getId()))).andExpect(status().isForbidden());
    }
    @Test void teacherCannotReadOutsideCourse() throws Exception {
        mvc.perform(get("/api/students/{id}", inside.getId()).with(user(teacher.getEmail()).roles("TEACHER"))).andExpect(status().isOk());
        mvc.perform(get("/api/students/{id}", outside.getId()).with(user(teacher.getEmail()).roles("TEACHER"))).andExpect(status().isForbidden());
    }
    @Test void teacherCannotCreateOutsideCourseFormation() throws Exception {
        mvc.perform(post("/api/formations").with(user(teacher.getEmail()).roles("TEACHER"))
            .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Outside\",\"strategy\":\"SIMILAR\",\"studentIds\":["+outside.getId()+"]}"))
            .andExpect(status().isForbidden());
    }
    @Test void administratorCanEnrollAndAssign() throws Exception {
        mvc.perform(put("/api/academic-admin/students/{id}/course", outside.getId()).with(user("admin").roles("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON).content("{\"courseId\":"+inside.getCourse().getId()+"}")).andExpect(status().isOk());
        mvc.perform(put("/api/academic-admin/teachers/{id}/units", teacher.getId()).with(user("admin").roles("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON).content("{\"courseUnitIds\":["+other.getId()+"]}")).andExpect(status().isOk());
        mvc.perform(post("/api/students/{id}/academic-records", outside.getId()).with(user(teacher.getEmail()).roles("TEACHER"))
            .contentType(MediaType.APPLICATION_JSON).content(grade(other.getId()))).andExpect(status().isCreated());
    }
    @Test void teacherCannotAssignThemself() throws Exception {
        mvc.perform(put("/api/academic-admin/teachers/{id}/units", teacher.getId()).with(user(teacher.getEmail()).roles("TEACHER"))
            .contentType(MediaType.APPLICATION_JSON).content("{\"courseUnitIds\":["+other.getId()+"]}"))
            .andExpect(status().isForbidden());
    }
}
