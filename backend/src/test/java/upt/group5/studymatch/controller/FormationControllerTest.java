package upt.group5.studymatch.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import upt.group5.studymatch.dto.CreateFormationRequest;
import upt.group5.studymatch.dto.FormationResponse;
import upt.group5.studymatch.dto.FormationSummaryResponse;
import upt.group5.studymatch.dto.StudyGroupResponse;
import upt.group5.studymatch.exception.ApiExceptionHandler;
import upt.group5.studymatch.exception.InvalidGroupConfigurationException;
import upt.group5.studymatch.model.FormationStrategy;
import upt.group5.studymatch.service.FormationService;
import upt.group5.studymatch.service.AcademicScopeService;
import org.springframework.test.util.ReflectionTestUtils;
import static org.mockito.Mockito.doThrow;

class FormationControllerTest {

    private MockMvc mockMvc;
    private FormationService formationService;
    private AcademicScopeService academicScope;

    @BeforeEach
    void setUp() {

        formationService = mock(FormationService.class);
        academicScope = mock(AcademicScopeService.class);
        // Standalone MockMvc does not perform Spring field injection.
        FormationController controller = new FormationController(formationService);
        ReflectionTestUtils.setField(controller, "academicScope", academicScope);
        when(academicScope.canAccessFormation(1L)).thenReturn(true);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void shouldCreateFormation() throws Exception {

        when(formationService.createFormation(
                any(CreateFormationRequest.class),
                eq("teacher@test.com")
        )).thenReturn(createResponse(false));

        mockMvc.perform(post("/api/formations")
                .principal(new UsernamePasswordAuthenticationToken(
                        "teacher@test.com", null, List.of()))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Test formation",
                            "strategy": "COMPLEMENTARY",
                            "studentIds": [1, 2, 3, 4]
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test formation"))
                .andExpect(jsonPath("$.strategy").value("COMPLEMENTARY"))
                .andExpect(jsonPath("$.createdBy").value(10))
                .andExpect(jsonPath("$.selectedStudentIds.length()").value(4))
                .andExpect(jsonPath("$.generated").value(false));

        verify(formationService).createFormation(
                any(CreateFormationRequest.class),
                eq("teacher@test.com")
        );
    }

    @Test
    void shouldGenerateFormation() throws Exception {

        when(formationService.generateFormation(1L))
                .thenReturn(createResponse(true));

        mockMvc.perform(post("/api/formations/1/generate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.generated").value(true))
                .andExpect(jsonPath("$.groups.length()").value(1))
                .andExpect(jsonPath("$.groups[0].number").value(1))
                .andExpect(jsonPath("$.groups[0].score").value(0.85))
                .andExpect(jsonPath("$.groups[0].studentIds.length()").value(4))
                .andExpect(jsonPath("$.overallScore").value(0.85));

        verify(formationService).generateFormation(1L);
    }

    @Test
    void shouldListFormations() throws Exception {

        FormationSummaryResponse summary = new FormationSummaryResponse(
                1L,
                "Test formation",
                FormationStrategy.COMPLEMENTARY,
                LocalDateTime.of(2026, 12, 5, 10, 0),
                10L,
                4,
                0,
                1
        );

        when(formationService.getFormations())
                .thenReturn(List.of(summary));

        mockMvc.perform(get("/api/formations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Test formation"))
                .andExpect(jsonPath("$[0].selectedStudentCount").value(4))
                .andExpect(jsonPath("$[0].excludedStudentCount").value(0))
                .andExpect(jsonPath("$[0].groupCount").value(1))
                .andExpect(jsonPath("$[0].generated").value(true));
    }

    @Test
    void shouldReturnEmptyFormationList() throws Exception {

        when(formationService.getFormations())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/formations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldRetrieveFormationWithGroups() throws Exception {

        when(formationService.getFormation(1L))
                .thenReturn(createResponse(true));

        mockMvc.perform(get("/api/formations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.createdBy").value(10))
                .andExpect(jsonPath("$.generated").value(true))
                .andExpect(jsonPath("$.groups.length()").value(1))
                .andExpect(jsonPath("$.groups[0].studentIds[0]").value(1))
                .andExpect(jsonPath("$.groups[0].studentIds[3]").value(4))
                .andExpect(jsonPath("$.groups[0].score").value(0.85))
                .andExpect(jsonPath("$.overallScore").value(0.85));
    }

    @Test
    void shouldRejectBlankFormationName() throws Exception {

        mockMvc.perform(post("/api/formations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "",
                            "strategy": "COMPLEMENTARY",
                            "studentIds": [1, 2, 3, 4]
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.name").exists());

        verifyNoInteractions(formationService);
    }

    @Test
    void shouldRejectMissingStrategy() throws Exception {

        mockMvc.perform(post("/api/formations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Test formation",
                            "studentIds": [1, 2, 3, 4]
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.strategy").exists());

        verifyNoInteractions(formationService);
    }

    @Test
    void shouldRejectInvalidStrategy() throws Exception {

        mockMvc.perform(post("/api/formations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Test formation",
                            "strategy": "INVALID",
                            "studentIds": [1, 2, 3, 4]
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());

        verifyNoInteractions(formationService);
    }

    @Test
    void shouldRejectEmptyStudentSelection() throws Exception {

        mockMvc.perform(post("/api/formations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Test formation",
                            "strategy": "SIMILAR",
                            "studentIds": []
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.studentIds").exists());

        verifyNoInteractions(formationService);
    }

    @Test
    void shouldRejectNegativeStudentId() throws Exception {

        mockMvc.perform(post("/api/formations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Test formation",
                            "strategy": "SIMILAR",
                            "studentIds": [1, -2, 3, 4]
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").exists());

        verifyNoInteractions(formationService);
    }

    @Test
    void shouldRejectDuplicateStudentIds() throws Exception {

        when(formationService.createFormation(
                any(CreateFormationRequest.class),
                nullable(String.class)
        )).thenThrow(new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Duplicate student ID: 2"
        ));

        mockMvc.perform(post("/api/formations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Test formation",
                            "strategy": "COMPLEMENTARY",
                            "studentIds": [1, 2, 2, 4]
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("Duplicate student ID: 2"));
    }

    @Test
    void shouldRejectNonExistingStudent() throws Exception {

        when(formationService.createFormation(
                any(CreateFormationRequest.class),
                nullable(String.class)
        )).thenThrow(new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Student not found: 99"
        ));

        mockMvc.perform(post("/api/formations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Test formation",
                            "strategy": "SIMILAR",
                            "studentIds": [1, 2, 3, 99]
                        }
                        """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Student not found: 99"));
    }

    @Test
    void shouldRejectNonExistingFormation() throws Exception {

        when(formationService.getFormation(99L))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Formation not found: 99"
                ));

        mockMvc.perform(get("/api/formations/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Formation not found: 99"));
    }

    @Test
    void shouldRejectRepeatedGeneration() throws Exception {

        when(formationService.generateFormation(1L))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Formation has already been generated"
                ));

        mockMvc.perform(post("/api/formations/1/generate"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldReturnExcludedStudentsWhenGenerationFails() throws Exception {

        when(formationService.generateFormation(1L))
                .thenThrow(new InvalidGroupConfigurationException(
                        3,
                        List.of(4L, 5L)
                ));

        mockMvc.perform(post("/api/formations/1/generate"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(
                        "Cannot build groups of 4 or 5 for 3 students"))
                .andExpect(jsonPath("$.eligibleStudentCount").value(3))
                .andExpect(jsonPath("$.excludedStudentIds.length()").value(2))
                .andExpect(jsonPath("$.excludedStudentIds[0]").value(4))
                .andExpect(jsonPath("$.excludedStudentIds[1]").value(5));
    }

    @Test
    void shouldRejectNonNumericFormationId() throws Exception {

        mockMvc.perform(get("/api/formations/abc"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(formationService);
    }

    @Test
    void shouldRejectMissingRequestBody() throws Exception {

        mockMvc.perform(post("/api/formations")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());

        verifyNoInteractions(formationService);
    }

    @Test
    void shouldRejectFormationGenerationOutsideAcademicScope() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "Outside academic scope"))
                .when(academicScope).requireComparableFormation(1L);
        mockMvc.perform(post("/api/formations/1/generate"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(formationService);
    }

    @Test
    void shouldHideFormationsOutsideAcademicScope() throws Exception {
        FormationSummaryResponse visible = new FormationSummaryResponse(
                1L, "Visible", FormationStrategy.COMPLEMENTARY,
                LocalDateTime.of(2026, 12, 5, 10, 0), 10L, 4, 0, 1);
        FormationSummaryResponse hidden = new FormationSummaryResponse(
                2L, "Hidden", FormationStrategy.COMPLEMENTARY,
                LocalDateTime.of(2026, 12, 5, 10, 0), 10L, 4, 0, 1);
        when(formationService.getFormations()).thenReturn(List.of(visible, hidden));
        when(academicScope.canAccessFormation(2L)).thenReturn(false);
        mockMvc.perform(get("/api/formations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1));
    }

    // creates a response before or after group generation
    private FormationResponse createResponse(boolean generated) {

        List<StudyGroupResponse> groups = generated
                ? List.of(new StudyGroupResponse(
                        1L,
                        1,
                        new BigDecimal("0.8500"),
                        List.of(1L, 2L, 3L, 4L)
                ))
                : List.of();

        return new FormationResponse(
                1L,
                "Test formation",
                FormationStrategy.COMPLEMENTARY,
                LocalDateTime.of(2026, 12, 5, 10, 0),
                10L,
                List.of(1L, 2L, 3L, 4L),
                List.of(),
                groups
        );
    }
}