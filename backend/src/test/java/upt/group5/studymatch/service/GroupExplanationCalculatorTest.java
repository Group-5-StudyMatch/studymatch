package upt.group5.studymatch.service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import upt.group5.studymatch.dto.GroupExplanation;
import upt.group5.studymatch.model.FormationStrategy;
import upt.group5.studymatch.model.StudentCompetencyVector;

class GroupExplanationCalculatorTest {

    private static final double DELTA = 1e-9;

    @Test
    void shouldExplainComplementaryCoverageAndSimilarity() {
        var first = new StudentCompetencyVector(1L,
                List.of(0.9, 0.9, 0.9, 0.9, 0.3, 0.3, 0.3, 0.3));
        var second = new StudentCompetencyVector(2L,
                List.of(0.3, 0.3, 0.3, 0.3, 0.9, 0.9, 0.9, 0.9));
        var members = List.of(first, second);
        var result = GroupExplanationCalculator.explain(members, FormationStrategy.COMPLEMENTARY);

        assertEquals(0.9, result.coverageScore(), DELTA);
        assertEquals(0.4, result.similarityScore(), DELTA);
        assertEquals(8, result.competencies().size());
        assertTrue(result.weakCompetencies().isEmpty());
        assertEquals(List.of(1L), result.competencies().get(0).strongestStudentIds());
        assertEquals(List.of(2L), result.competencies().get(7).strongestStudentIds());
        assertTrue(result.summary().contains("coverage"));
    }

    @Test
    void shouldExplainSimilarityEvenWhenCoverageIsLow() {
        var scores = List.of(0.9, 0.9, 0.9, 0.9, 0.3, 0.3, 0.3, 0.3);
        var result = GroupExplanationCalculator.explain(List.of(
                new StudentCompetencyVector(1L, scores),
                new StudentCompetencyVector(2L, scores)), FormationStrategy.SIMILAR);

        assertEquals(1.0, result.similarityScore(), DELTA);
        assertEquals(0.6, result.coverageScore(), DELTA);
        assertEquals(List.of(5, 6, 7, 8), result.weakCompetencies().stream()
                .map(c -> c.competencyIndex()).toList());
        assertTrue(result.summary().contains("similarity"));
    }

    @Test
    void shouldTreatExactlyHalfAsCoveredAndBelowHalfAsWeak() {
        var result = GroupExplanationCalculator.explain(List.of(
                new StudentCompetencyVector(1L, List.of(0.5, 0.499, 1.0, 0.0, 0.5, 0.5, 0.5, 0.5))),
                FormationStrategy.COMPLEMENTARY);
        assertEquals(0.5, result.weakThreshold(), DELTA);
        assertFalse(result.competencies().get(0).weakSpot());
        assertTrue(result.competencies().get(1).weakSpot());
        assertEquals(2, result.weakCompetencies().size());
    }

    @Test
    void shouldDistinguishUnknownFromDocumentedZero() {
        var first = new StudentCompetencyVector(1L,
                Arrays.asList(null, 0.0, 0.8, 0.5, 0.5, 0.5, 0.5, 0.5));
        var second = new StudentCompetencyVector(2L,
                Arrays.asList(null, null, 0.8, 0.5, 0.5, 0.5, 0.5, 0.5));
        var result = GroupExplanationCalculator.explain(List.of(second, first), FormationStrategy.COMPLEMENTARY);
        var unknown = result.competencies().get(0);
        var zero = result.competencies().get(1);
        assertEquals(0.0, unknown.maxScore(), DELTA);
        assertNull(unknown.documentedMaxScore());
        assertEquals(2, unknown.missingEvidenceCount());
        assertTrue(unknown.strongestStudentIds().isEmpty());
        assertTrue(unknown.weakSpot());
        assertEquals(0.0, zero.documentedMaxScore(), DELTA);
        assertEquals(1, zero.missingEvidenceCount());
        assertEquals(List.of(1L), zero.strongestStudentIds());
        assertEquals(List.of(1L, 2L), result.competencies().get(2).strongestStudentIds());
        assertTrue(result.summary().contains("Missing information"));
    }

    @Test
    void shouldPreserveCatalogIdentityAndImmutableResults() {
        var skills = IntStream.rangeClosed(1, 8)
                .mapToObj(i -> new StudentCompetencyVector.SkillIdentity(100L + i, "Skill " + i))
                .toList();
        var member = new StudentCompetencyVector(1L,
                List.of(0.8, 0.2, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5), skills);
        GroupExplanation result = GroupExplanationCalculator.explain(List.of(member), FormationStrategy.COMPLEMENTARY);
        assertEquals(101L, result.competencies().get(0).skillId());
        assertEquals("Skill 1", result.competencies().get(0).skillName());
        assertThrows(UnsupportedOperationException.class, () -> result.competencies().clear());
        assertThrows(UnsupportedOperationException.class, () -> result.weakCompetencies().clear());
        assertThrows(UnsupportedOperationException.class, () -> result.competencies().get(0).strongestStudentIds().clear());
    }

    @Test
    void shouldRejectMissingGroupOrStrategy() {
        assertThrows(IllegalArgumentException.class,
                () -> GroupExplanationCalculator.explain(List.of(), FormationStrategy.COMPLEMENTARY));
        assertThrows(IllegalArgumentException.class,
                () -> GroupExplanationCalculator.explain(null, FormationStrategy.COMPLEMENTARY));
        var member = new StudentCompetencyVector(1L, List.of(0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5));
        assertThrows(IllegalArgumentException.class,
                () -> GroupExplanationCalculator.explain(List.of(member), null));
    }
}
