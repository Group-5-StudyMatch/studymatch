package upt.group5.studymatch.controller;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import upt.group5.studymatch.dto.MatchingGroupResult;
import upt.group5.studymatch.dto.MatchingResult;
import upt.group5.studymatch.exception.InvalidGroupConfigurationException;
import upt.group5.studymatch.model.Formation;
import upt.group5.studymatch.model.FormationStrategy;
import upt.group5.studymatch.model.Role;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.model.User;
import upt.group5.studymatch.repository.FormationRepository;
import upt.group5.studymatch.repository.FormationStudentRepository;
import upt.group5.studymatch.repository.GroupMemberRepository;
import upt.group5.studymatch.repository.StudentRepository;
import upt.group5.studymatch.repository.StudyGroupRepository;
import upt.group5.studymatch.repository.UserRepository;
import upt.group5.studymatch.service.MatchingService;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "app.security.enabled=true")
class FormationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FormationRepository formationRepository;

    @Autowired
    private FormationStudentRepository formationStudentRepository;

    @Autowired
    private StudyGroupRepository studyGroupRepository;

    @Autowired
    private GroupMemberRepository groupMemberRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private MatchingService matchingService;

    @Autowired private upt.group5.studymatch.repository.CourseRepository courses;
    @Autowired private upt.group5.studymatch.repository.CourseUnitRepository units;

    private User teacher;
    private User admin;
    private List<Long> studentIds;

    @BeforeEach
    void setUp() {

        // create users with unique email addresses
        teacher = userRepository.save(new User(
                "teacher-" + UUID.randomUUID() + "@test.com",
                "test-password-hash",
                Role.TEACHER
        ));

        admin = userRepository.save(new User(
                "admin-" + UUID.randomUUID() + "@test.com",
                "test-password-hash",
                Role.ADMIN
        ));

        var course = courses.save(new upt.group5.studymatch.model.Course("Formation test course"));
        var unit = units.save(new upt.group5.studymatch.model.CourseUnit("Formation test unit", course));
        teacher.setTeachingUnits(java.util.Set.of(unit));
        teacher = userRepository.save(teacher);

        // create students for formation testing
        studentIds = new ArrayList<>();

        for (int i = 0; i < 5; i++) {

            String identifier = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 8);

            Student student = studentRepository.save(
                    new Student(
                            identifier,
                            "Test student " + i,
                            identifier + "@test.com"
                    )
            );

            student.setCourse(course);
            studentRepository.save(student);
            studentIds.add(student.getId());
        }

        studentIds.sort(Long::compareTo);
    }

    @Test
    void shouldAllowTeacherToCreateFormation() throws Exception {

        long formationId = createFormation(teacher);

        Formation formation = formationRepository
                .findById(formationId)
                .orElseThrow();

        assertEquals(teacher.getId(), formation.getCreatedBy());
        assertEquals(
                FormationStrategy.COMPLEMENTARY,
                formation.getStrategy()
        );

        assertNotNull(formation.getCreatedAt());

        assertEquals(
                5,
                formationStudentRepository
                        .findByFormationIdOrderByStudentIdAsc(formationId)
                        .size()
        );

        assertFalse(
                studyGroupRepository.existsByFormationId(formationId)
        );
    }

    @Test
    void shouldAllowAdminToCreateFormation() throws Exception {

        long formationId = createFormation(admin);

        Formation formation = formationRepository
                .findById(formationId)
                .orElseThrow();

        assertEquals(admin.getId(), formation.getCreatedBy());
        assertNotNull(formation.getCreatedAt());
    }

    @Test
    void shouldGenerateAndPersistGroupsAndMembers() throws Exception {

        long formationId = createFormation(teacher);

        List<Long> eligibleIds = List.copyOf(
                studentIds.subList(0, 4)
        );

        Long excludedId = studentIds.get(4);

        when(matchingService.generateFormation(
                studentIds,
                FormationStrategy.COMPLEMENTARY
        )).thenReturn(new MatchingResult(
                FormationStrategy.COMPLEMENTARY,
                List.of(new MatchingGroupResult(
                        1,
                        eligibleIds,
                        0.85
                )),
                List.of(excludedId)
        ));

        mockMvc.perform(post(
                        "/api/formations/{id}/generate",
                        formationId
                )
                .with(user(teacher.getEmail()).roles("TEACHER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.generated").value(true))
                .andExpect(jsonPath("$.groups.length()").value(1))
                .andExpect(jsonPath("$.groups[0].score").value(0.85))
                .andExpect(jsonPath("$.groups[0].studentIds.length()").value(4))
                .andExpect(jsonPath("$.excludedStudents.length()").value(1))
                .andExpect(jsonPath("$.excludedStudents[0].studentId")
                        .value(excludedId))
                .andExpect(jsonPath("$.overallScore").value(0.85));

        // verify that the generated group was persisted
        assertEquals(
                1,
                studyGroupRepository
                        .findByFormationIdOrderByNumberAsc(formationId)
                        .size()
        );

        // verify that all eligible students were persisted as members
        var members = groupMemberRepository
                .findByFormationIdOrderByStudentIdAsc(formationId);

        assertEquals(4, members.size());

        List<Long> persistedStudentIds = members.stream()
                .map(member -> member.getStudent().getId())
                .toList();

        assertEquals(
                new HashSet<>(eligibleIds),
                new HashSet<>(persistedStudentIds)
        );

        assertEquals(
                persistedStudentIds.size(),
                new HashSet<>(persistedStudentIds).size()
        );

        assertFalse(persistedStudentIds.contains(excludedId));

        // verify that the excluded student was persisted
        var exclusions = formationStudentRepository
                .findByFormationIdAndExcludedTrueOrderByStudentIdAsc(
                        formationId
                );

        assertEquals(1, exclusions.size());
        assertEquals(
                excludedId,
                exclusions.get(0).getStudent().getId()
        );

        // retrieve the persisted formation through the api
        mockMvc.perform(get("/api/formations/{id}", formationId)
                .with(user(teacher.getEmail()).roles("TEACHER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.generated").value(true))
                .andExpect(jsonPath("$.groups.length()").value(1))
                .andExpect(jsonPath("$.groups[0].studentIds.length()").value(4))
                .andExpect(jsonPath("$.excludedStudents.length()").value(1))
                .andExpect(jsonPath("$.overallScore").value(0.85));

        // verify that repeated generation is rejected
        mockMvc.perform(post(
                        "/api/formations/{id}/generate",
                        formationId
                )
                .with(user(teacher.getEmail()).roles("TEACHER")))
                .andExpect(status().isConflict());

        verify(matchingService, times(1)).generateFormation(
                studentIds,
                FormationStrategy.COMPLEMENTARY
        );
    }

    @Test
    void shouldAllowAdminToGenerateFormation() throws Exception {

        long formationId = createFormation(admin);

        when(matchingService.generateFormation(
                studentIds,
                FormationStrategy.COMPLEMENTARY
        )).thenReturn(new MatchingResult(
                FormationStrategy.COMPLEMENTARY,
                List.of(new MatchingGroupResult(
                        1,
                        studentIds,
                        0.90
                )),
                List.of()
        ));

        mockMvc.perform(post(
                        "/api/formations/{id}/generate",
                        formationId
                )
                .with(user(admin.getEmail()).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.generated").value(true))
                .andExpect(jsonPath("$.groups[0].studentIds.length()").value(5));

        assertEquals(
                5,
                groupMemberRepository
                        .findByFormationIdOrderByStudentIdAsc(formationId)
                        .size()
        );
    }

    @Test
    void shouldAllowTeacherAndAdminToListFormations() throws Exception {

        createFormation(teacher);

        mockMvc.perform(get("/api/formations")
                .with(user(teacher.getEmail()).roles("TEACHER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mockMvc.perform(get("/api/formations")
                .with(user(admin.getEmail()).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldAllowTeacherAndAdminToRetrieveFormation() throws Exception {

        long formationId = createFormation(teacher);

        mockMvc.perform(get("/api/formations/{id}", formationId)
                .with(user(teacher.getEmail()).roles("TEACHER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(formationId));

        mockMvc.perform(get("/api/formations/{id}", formationId)
                .with(user(admin.getEmail()).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(formationId));
    }

    @Test
    void shouldRejectStudentAccessToAllFormationEndpoints() throws Exception {

        long formationId = createFormation(teacher);

        mockMvc.perform(post("/api/formations")
                .with(user("student@test.com").roles("STUDENT"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(createRequestBody("Forbidden formation")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post(
                        "/api/formations/{id}/generate",
                        formationId
                )
                .with(user("student@test.com").roles("STUDENT")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/formations")
                .with(user("student@test.com").roles("STUDENT")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/formations/{id}", formationId)
                .with(user("student@test.com").roles("STUDENT")))
                .andExpect(status().isForbidden());

        verifyNoInteractions(matchingService);
    }

    @Test
    void shouldRejectUnauthenticatedAccessToAllFormationEndpoints()
            throws Exception {

        mockMvc.perform(post("/api/formations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createRequestBody("Unauthorized formation")))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/formations/1/generate"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/formations"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/formations/1"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(matchingService);
    }

    @Test
    void shouldNotPersistGroupsWhenGenerationFails() throws Exception {

        long formationId = createFormation(teacher);

        List<Long> excludedIds = List.copyOf(
                studentIds.subList(3, 5)
        );

        when(matchingService.generateFormation(
                studentIds,
                FormationStrategy.COMPLEMENTARY
        )).thenThrow(new InvalidGroupConfigurationException(
                3,
                excludedIds
        ));

        mockMvc.perform(post(
                        "/api/formations/{id}/generate",
                        formationId
                )
                .with(user(teacher.getEmail()).roles("TEACHER")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.eligibleStudentCount").value(3))
                .andExpect(jsonPath("$.excludedStudentIds.length()").value(2));

        assertFalse(
                studyGroupRepository.existsByFormationId(formationId)
        );

        assertTrue(
                groupMemberRepository
                        .findByFormationIdOrderByStudentIdAsc(formationId)
                        .isEmpty()
        );

        assertTrue(
                formationStudentRepository
                        .findByFormationIdAndExcludedTrueOrderByStudentIdAsc(
                                formationId
                        )
                        .isEmpty()
        );

        // verify that the original student selection was preserved
        assertEquals(
                5,
                formationStudentRepository
                        .findByFormationIdOrderByStudentIdAsc(formationId)
                        .size()
        );
    }

    @Test
    void shouldRejectDuplicateStudentSelection() throws Exception {

        long initialCount = formationRepository.count();

        String requestBody = """
                {
                    "name": "Duplicate selection",
                    "strategy": "COMPLEMENTARY",
                    "studentIds": [%d, %d]
                }
                """.formatted(studentIds.get(0), studentIds.get(0));

        mockMvc.perform(post("/api/formations")
                .with(user(teacher.getEmail()).roles("TEACHER"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());

        assertEquals(initialCount, formationRepository.count());
    }

    // creates a formation through the api and retrieves its identifier
    private long createFormation(User creator) throws Exception {

        String formationName = "Formation " + UUID.randomUUID();

        mockMvc.perform(post("/api/formations")
                .with(user(creator.getEmail())
                        .roles(creator.getRole().name()))
                .contentType(MediaType.APPLICATION_JSON)
                .content(createRequestBody(formationName)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.createdBy").value(creator.getId()))
                .andExpect(jsonPath("$.generated").value(false));

        return formationRepository.findAll()
                .stream()
                .filter(formation ->
                        formation.getName().equals(formationName))
                .findFirst()
                .orElseThrow()
                .getId();
    }

    // builds a valid formation request using the test students
    private String createRequestBody(String name) {

        return """
                {
                    "name": "%s",
                    "strategy": "COMPLEMENTARY",
                    "studentIds": %s
                }
                """.formatted(name, studentIds.toString());
    }
}