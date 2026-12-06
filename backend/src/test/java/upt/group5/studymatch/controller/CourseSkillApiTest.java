package upt.group5.studymatch.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import upt.group5.studymatch.model.*;
import upt.group5.studymatch.repository.*;
import upt.group5.studymatch.service.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {"app.security.enabled=true", "app.jwt.secret=StudyMatchTestSecretKeyWithAtLeast32Characters"})
@Transactional
class CourseSkillApiTest {
    @Autowired MockMvc mvc;
    @Autowired CourseRepository courses;
    @Autowired CourseUnitRepository units;
    @Autowired SkillRepository skills;
    @Autowired StudentRepository students;
    @Autowired UserRepository users;
    @Autowired SelfAssessmentRepository assessments;
    @Autowired AcademicRecordRepository grades;
    @Autowired CourseUnitSkillRepository mappings;
    @Autowired StudentEligibilityService eligibility;
    @Autowired StudentCompetencyVectorService vectors;
    @Autowired MatchingService matching;
    Course first, second;
    CourseUnit unit, otherUnit;
    Student a, b;
    User teacher, studentUser;
    List<Skill> firstSkills, secondSkills;
    String suffix;
    @BeforeEach void setup() {
        suffix = UUID.randomUUID().toString();
        first = courses.save(new Course("Computing " + suffix));
        second = courses.save(new Course("Psychology " + suffix));
        firstSkills = makeSkills("Tech"); secondSkills = makeSkills("Psych");
        first.setSkills(new HashSet<>(firstSkills)); second.setSkills(new HashSet<>(secondSkills));
        courses.save(first); courses.save(second);
        unit = units.save(new CourseUnit("Computing subject", first));
        otherUnit = units.save(new CourseUnit("Psychology subject", second));
        a = new Student("A"+suffix, "Student A", "a"+suffix+"@test.com"); a.setCourse(first); a = students.save(a);
        b = new Student("B"+suffix, "Student B", "b"+suffix+"@test.com"); b.setCourse(second); b = students.save(b);
        teacher = new User("t"+suffix+"@test.com", "hash", Role.TEACHER); teacher.setTeachingUnits(Set.of(unit)); teacher = users.save(teacher);
        studentUser = new User("s"+suffix+"@test.com", "hash", Role.STUDENT); studentUser.setStudent(b); studentUser = users.save(studentUser);
    }
    List<Skill> makeSkills(String prefix) {
        return java.util.stream.IntStream.rangeClosed(1,8).mapToObj(i -> skills.save(new Skill(prefix + " " + i + " " + suffix))).toList();
    }
    String weight(Long id) { return "{\"skillId\":"+id+",\"weight\":0.8}"; }
    String questionnaire(List<Skill> entries) {
        return "{\"skills\":[" + entries.stream().map(s -> "{\"skillId\":"+s.getId()+",\"level\":2}").collect(java.util.stream.Collectors.joining(",")) + "]}";
    }
    @Test void studentGetsOnlyTheirDegreeSkills() throws Exception {
        mvc.perform(get("/api/students/{id}/skills", b.getId()).with(user(studentUser.getEmail()).roles("STUDENT")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(8))
            .andExpect(jsonPath("$[0].name").value(secondSkills.get(0).getName()));
        mvc.perform(get("/api/students/{id}/skills", a.getId()).with(user(studentUser.getEmail()).roles("STUDENT")))
            .andExpect(status().isForbidden());
    }
    @Test void teacherCanMapOnlyAssignedUnitsAndTheirSkills() throws Exception {
        mvc.perform(put("/api/course-units/{id}/skills", unit.getId()).with(user(teacher.getEmail()).roles("TEACHER"))
            .contentType(MediaType.APPLICATION_JSON).content(weight(firstSkills.get(0).getId()))).andExpect(status().isOk());
        mvc.perform(put("/api/course-units/{id}/skills", unit.getId()).with(user(teacher.getEmail()).roles("TEACHER"))
            .contentType(MediaType.APPLICATION_JSON).content(weight(secondSkills.get(0).getId()))).andExpect(status().isBadRequest());
        mvc.perform(put("/api/course-units/{id}/skills", otherUnit.getId()).with(user(teacher.getEmail()).roles("TEACHER"))
            .contentType(MediaType.APPLICATION_JSON).content(weight(secondSkills.get(0).getId()))).andExpect(status().isForbidden());
    }
    @Test void onboardingRejectsOtherDegreeAndBuildsEightCorrectAxes() throws Exception {
        mvc.perform(post("/api/students/{id}/onboarding", b.getId()).with(user(studentUser.getEmail()).roles("STUDENT"))
            .contentType(MediaType.APPLICATION_JSON).content(questionnaire(firstSkills))).andExpect(status().isBadRequest());
        assertFalse(eligibility.isEligible(b.getId()));
        mvc.perform(post("/api/students/{id}/onboarding", b.getId()).with(user(studentUser.getEmail()).roles("STUDENT"))
            .contentType(MediaType.APPLICATION_JSON).content(questionnaire(secondSkills))).andExpect(status().is2xxSuccessful());
        assertTrue(eligibility.isEligible(b.getId()));
        var vector = vectors.buildVector(b.getId());
        assertEquals(8, vector.getScores().size());
        assertEquals(secondSkills.get(0).getId(), vector.getSkill(0).id());
        assertEquals(2.0/3, vector.getScore(0), 0.0001);
    }
    @Test void academicScoreUsesCourseSpecificMapping() {
        mappings.save(new CourseUnitSkill(otherUnit, secondSkills.get(0), 0.9));
        grades.save(new AcademicRecord(b, otherUnit, "Exam", 17));
        assertTrue(eligibility.isEligible(b.getId()));
        var vector = vectors.buildVector(b.getId());
        assertEquals(secondSkills.get(0).getId(), vector.getSkill(0).id());
        assertEquals(0.85, vector.getScore(0), 0.0001);
    }
    @Test void bothMatchingStrategiesUsePsychologyAxes() {
        var ids = new java.util.ArrayList<Long>();
        for (int i = 0; i < 4; i++) {
            var student = new Student("M"+i+suffix, "Psychology student "+i, "m"+i+suffix+"@test.com");
            student.setCourse(second); student = students.save(student); ids.add(student.getId());
            for (int j = 0; j < 8; j++) assessments.save(new SelfAssessment(student, secondSkills.get(j), (i+j)%4));
        }
        for (var strategy : FormationStrategy.values()) {
            var result = matching.generateFormation(ids, strategy);
            assertEquals(1, result.getGroups().size());
            var group = result.getGroups().get(0);
            assertEquals(4, group.getStudentIds().size());
            assertEquals(8, group.getExplanation().competencies().size());
            assertEquals(secondSkills.get(0).getId(), group.getExplanation().competencies().get(0).skillId());
        }
    }
    @Test void eightUnrelatedAnswersDoNotMakeStudentEligible() {
        for (var skill : firstSkills) assessments.save(new SelfAssessment(b, skill, 2));
        assertFalse(eligibility.isEligible(b.getId()));
        assertTrue(vectors.buildVector(b.getId()).getScores().stream().allMatch(score -> score == 0.0));
    }
    @Test void legacyCatalogueRemainsEightWhenNewSkillsExist() {
        var legacy = CourseSkillCatalog.legacy(skills.findAll());
        assertEquals(8, legacy.size());
        assertEquals(CourseSkillCatalog.LEGACY_NAMES, legacy.stream().map(Skill::getName).collect(java.util.stream.Collectors.toSet()));
    }
    @Test void incompleteCatalogueIsNotEligible() {
        var course = courses.save(new Course("Unconfigured " + suffix));
        var fresh = new Student("C"+suffix, "No catalogue", "c"+suffix+"@test.com");
        fresh.setCourse(course); fresh = students.save(fresh);
        assertFalse(eligibility.isEligible(fresh.getId()));
    }
    @Test void adminCannotMixDegrees() throws Exception {
        mvc.perform(post("/api/formations").with(user("admin").roles("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Mixed\",\"strategy\":\"SIMILAR\",\"studentIds\":["+a.getId()+","+b.getId()+"]}"))
            .andExpect(status().isBadRequest());
    }
    @Test void foreignSkillCannotBeNewGoal() throws Exception {
        mvc.perform(post("/api/students/{id}/goals", b.getId()).with(user(studentUser.getEmail()).roles("STUDENT"))
            .contentType(MediaType.APPLICATION_JSON).content("{\"skillId\":"+firstSkills.get(0).getId()+",\"targetLevel\":2}"))
            .andExpect(status().isBadRequest());
    }
    @Test void teacherCannotPublishCatalogue() throws Exception {
        mvc.perform(put("/api/academic-admin/courses/{id}/skills", first.getId()).with(user(teacher.getEmail()).roles("TEACHER"))
            .contentType(MediaType.APPLICATION_JSON).content("{\"names\":[\"a\",\"b\",\"c\",\"d\",\"e\",\"f\",\"g\",\"h\"]}"))
            .andExpect(status().isForbidden());
    }
    @Test void administratorCanPublishExactlyEightSkillsOnce() throws Exception {
        var course = courses.save(new Course("New degree " + suffix));
        String body = "{\"names\":[\"Research Methods\",\"Statistical Analysis\",\"Clinical Reasoning\",\"Psychological Assessment\",\"Communication\",\"Behavioral Analysis\",\"Ethical Reasoning\",\"Scientific Writing\"]}";
        mvc.perform(put("/api/academic-admin/courses/{id}/skills", course.getId()).with(user("admin").roles("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(8));
        mvc.perform(put("/api/academic-admin/courses/{id}/skills", course.getId()).with(user("admin").roles("ADMIN"))
            .contentType(MediaType.APPLICATION_JSON).content(body.replace("Research Methods", "Different skill"))).andExpect(status().isConflict());
    }
}
