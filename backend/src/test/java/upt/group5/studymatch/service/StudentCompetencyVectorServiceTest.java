package upt.group5.studymatch.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import upt.group5.studymatch.dto.CompetencyScoreDTO;
import upt.group5.studymatch.model.StudentCompetencyVector;

class StudentCompetencyVectorServiceTest {

    private CompetencyScoreService competencyScoreService;

    private StudentCompetencyVectorService service;

    @BeforeEach
    void setUp() {

        competencyScoreService =
                mock(CompetencyScoreService.class);

        service = new StudentCompetencyVectorService(
                competencyScoreService
        );
    }

    @Test
    void shouldBuildVectorWithEightCompetencies() {

        List<Double> scores = List.of(
                0.8, 0.6, 0.9, 0.4,
                0.5, 0.7, 0.3, 0.2
        );

        List<CompetencyScoreDTO> competencies =
                createCompetencies(scores);

        when(competencyScoreService.calculateScores(1L))
                .thenReturn(competencies);

        StudentCompetencyVector vector =
                service.buildVector(1L);

        assertEquals(1L, vector.getStudentId());
        assertEquals(8, vector.getScores().size());
        assertEquals(scores, vector.getScores());

        verify(competencyScoreService).calculateScores(1L);
    }

    @Test
    void shouldReplaceUnknownCompetenciesWithZero() {

        List<Double> scores = Arrays.asList(
                0.8, null, 0.9, null,
                0.5, 0.7, null, 0.2
        );

        List<CompetencyScoreDTO> competencies =
                createCompetencies(scores);

        when(competencyScoreService.calculateScores(1L))
                .thenReturn(competencies);

        StudentCompetencyVector vector =
                service.buildVector(1L);

        assertEquals(
                List.of(
                        0.8, 0.0, 0.9, 0.0,
                        0.5, 0.7, 0.0, 0.2
                ),
                vector.getScores()
        );

        assertNull(vector.getDocumentedScore(1));
        assertEquals(0.8, vector.getDocumentedScore(0), 0.0001);

        // unknown scores must remain unchanged in the original data
        assertNull(competencies.get(1).getScore());
        assertNull(competencies.get(3).getScore());
        assertNull(competencies.get(6).getScore());
    }

    @Test
    void shouldPreserveCompetencyOrder() {

        List<Double> scores = List.of(
                0.1, 0.2, 0.3, 0.4,
                0.5, 0.6, 0.7, 0.8
        );

        List<CompetencyScoreDTO> competencies =
                createCompetencies(scores);

        when(competencyScoreService.calculateScores(1L))
                .thenReturn(competencies);

        StudentCompetencyVector vector =
                service.buildVector(1L);

        for (int i = 0; i < scores.size(); i++) {

            assertEquals(
                    scores.get(i),
                    vector.getScore(i),
                    0.0001
            );
        }
    }

    @Test
    void shouldRejectIncompleteCompetencyVector() {

        List<CompetencyScoreDTO> competencies =
                createCompetencies(
                        List.of(
                                0.1, 0.2, 0.3, 0.4,
                                0.5, 0.6, 0.7
                        )
                );

        when(competencyScoreService.calculateScores(1L))
                .thenReturn(competencies);

        var exception = assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> service.buildVector(1L)
        );
        assertEquals(409, exception.getStatusCode().value());
    }

    @Test
    void shouldPreserveAcademicZeroScore() {

        List<Double> scores = List.of(
                0.0, 0.8, 0.9, 0.4,
                0.5, 0.7, 0.3, 0.2
        );

        List<CompetencyScoreDTO> competencies =
                createCompetencies(scores);

        when(competencyScoreService.calculateScores(1L))
                .thenReturn(competencies);

        StudentCompetencyVector vector =
                service.buildVector(1L);

        assertEquals(0.0, vector.getScore(0), 0.0001);
        assertEquals(0.0, vector.getDocumentedScore(0), 0.0001);
        assertEquals(0.8, vector.getScore(1), 0.0001);
    }

    private List<CompetencyScoreDTO> createCompetencies(
            List<Double> scores) {

        List<CompetencyScoreDTO> competencies =
                new ArrayList<>();

        for (Double score : scores) {

            CompetencyScoreDTO competency =
                    mock(CompetencyScoreDTO.class);

            when(competency.getScore()).thenReturn(score);

            competencies.add(competency);
        }

        return competencies;
    }
}
