package upt.group5.studymatch.controller;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.server.ResponseStatusException;

import upt.group5.studymatch.exception.ApiExceptionHandler;
import upt.group5.studymatch.model.AcademicRecord;
import upt.group5.studymatch.model.Course;
import upt.group5.studymatch.model.CourseUnit;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.repository.CourseRepository;
import upt.group5.studymatch.repository.CourseUnitRepository;
import upt.group5.studymatch.service.AcademicRecordService;
import upt.group5.studymatch.service.CourseUnitSkillService;
import upt.group5.studymatch.service.OnboardingService;
import upt.group5.studymatch.service.StudentService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ApiValidationTest {
    private MockMvc mvc;
    private LocalValidatorFactoryBean validator;
    private StudentService students;
    private AcademicRecordService records;
    private CourseUnitSkillService mappings;
    private OnboardingService onboarding;
    private CourseRepository courses;
    private CourseUnitRepository units;

    @BeforeEach
    void setUp() {
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        students = mock(StudentService.class);
        records = mock(AcademicRecordService.class);
        mappings = mock(CourseUnitSkillService.class);
        onboarding = mock(OnboardingService.class);
        courses = mock(CourseRepository.class);
        units = mock(CourseUnitRepository.class);
        mvc = MockMvcBuilders.standaloneSetup(
                new StudentController(students, validator),
                new AcademicRecordController(records),
                new CourseUnitSkillController(mappings),
                new OnboardingController(onboarding),
                new CourseController(courses),
                new CourseUnitController(units, courses))
                .setValidator(validator)
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @AfterEach
    void tearDown() {
        validator.close();
    }

    @Test
    void rejectsBlankStudentNameAndInvalidEmail() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"institutionalNumber":"123","name":" ","email":"invalid"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists());
        verifyNoInteractions(students);
    }

    @Test
    void rejectsGradesOutsideAllowedRange() throws Exception {
        for (int grade : new int[]{-1, 21}) {
            mvc.perform(post("/api/students/1/academic-records")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"courseUnitId\":2,\"assessmentName\":\"Test\",\"grade\":" + grade + "}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.grade").exists());
        }
        verifyNoInteractions(records);
    }

    @Test
    void acceptsGradeBoundaries() throws Exception {
        Student student = new Student("123", "Test Student", "test@example.com");
        student.setId(1L);
        CourseUnit unit = new CourseUnit("Programming", new Course("Engineering"));
        unit.setId(2L);
        for (int grade : new int[]{0, 20}) {
            AcademicRecord record = new AcademicRecord(student, unit, "Test", grade);
            record.setId(3L);
            when(records.addAcademicRecord(1L, 2L, "Test", grade)).thenReturn(record);
            mvc.perform(post("/api/students/1/academic-records")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"courseUnitId\":2,\"assessmentName\":\"Test\",\"grade\":" + grade + "}"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.grade").value(grade));
        }
    }

    @Test
    void rejectsInvalidSkillWeight() throws Exception {
        mvc.perform(post("/api/course-units/1/skills")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"skillId\":2,\"weight\":1.1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.weight").exists());
        verifyNoInteractions(mappings);
    }

    @Test
    void rejectsIncompleteOnboarding() throws Exception {
        mvc.perform(post("/api/students/1/onboarding")
                .contentType(MediaType.APPLICATION_JSON).content("{\"skills\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.skills").exists());
        verifyNoInteractions(onboarding);
    }

    @Test
    void rejectsInvalidNestedOnboardingLevel() throws Exception {
        String answers = java.util.stream.IntStream.rangeClosed(1, 8)
                .mapToObj(i -> "{\"skillId\":" + i + ",\"level\":" + (i == 1 ? 4 : 2) + "}")
                .collect(java.util.stream.Collectors.joining(","));
        mvc.perform(post("/api/students/1/onboarding").contentType(MediaType.APPLICATION_JSON)
                .content("{\"skills\":[" + answers + "]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
        verifyNoInteractions(onboarding);
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        mvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed or missing request body"));
        verifyNoInteractions(courses);
    }

    @Test
    void preservesCourseUnitResponseShape() throws Exception {
        Course course = new Course("Engineering");
        course.setId(1L);
        CourseUnit unit = new CourseUnit("Programming", course);
        unit.setId(2L);
        when(units.findAll()).thenReturn(List.of(unit));
        mvc.perform(get("/api/course-units"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].name").value("Programming"))
                .andExpect(jsonPath("$[0].course.id").value(1))
                .andExpect(jsonPath("$[0].course.name").value("Engineering"));
        when(courses.findById(1L)).thenReturn(Optional.of(course));
        when(units.save(any(CourseUnit.class))).thenReturn(unit);
        mvc.perform(post("/api/course-units").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Programming\",\"courseId\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.course.id").value(1));
    }

    @Test
    void preservesServiceErrorStatusAndMessage() throws Exception {
        when(students.getStudentById(99L)).thenThrow(
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        mvc.perform(get("/api/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student not found"));
    }
}
