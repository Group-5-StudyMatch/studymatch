package upt.group5.studymatch.service;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import upt.group5.studymatch.model.AcademicRecord;
import upt.group5.studymatch.model.SelfAssessment;
import upt.group5.studymatch.model.Skill;
import upt.group5.studymatch.repository.AcademicRecordRepository;
import upt.group5.studymatch.repository.SelfAssessmentRepository;

class StudentEligibilityServiceTest {

    private AcademicRecordRepository academicRecordRepository;
    private SelfAssessmentRepository selfAssessmentRepository;

    private StudentEligibilityService service;

    @BeforeEach
    void setUp() {

        academicRecordRepository =
                mock(AcademicRecordRepository.class);

        selfAssessmentRepository =
                mock(SelfAssessmentRepository.class);

        service = new StudentEligibilityService(
                academicRecordRepository,
                selfAssessmentRepository,
                mock(upt.group5.studymatch.repository.StudentRepository.class)
        );
    }

    @Test
    void shouldAcceptStudentWithAcademicGrade() {

        AcademicRecord record = mock(AcademicRecord.class);

        when(record.getGrade()).thenReturn(16);

        when(academicRecordRepository.findByStudentId(1L))
                .thenReturn(List.of(record));

        assertTrue(service.isEligible(1L));

        // academic evidence is sufficient for eligibility
        verifyNoInteractions(selfAssessmentRepository);
    }

    @Test
    void shouldAcceptStudentWithGradeZero() {

        AcademicRecord record = mock(AcademicRecord.class);

        when(record.getGrade()).thenReturn(0);

        when(academicRecordRepository.findByStudentId(1L))
                .thenReturn(List.of(record));

        assertTrue(service.isEligible(1L));
    }

    @Test
    void shouldAcceptStudentWithCompletedOnboarding() {

        List<SelfAssessment> assessments = createAssessments(8);

        when(academicRecordRepository.findByStudentId(1L))
                .thenReturn(List.of());

        when(selfAssessmentRepository.findByStudentId(1L))
                .thenReturn(assessments);

        assertTrue(service.isEligible(1L));
    }

    @Test
    void shouldRejectStudentWithoutAcademicRecordsOrOnboarding() {

        when(academicRecordRepository.findByStudentId(1L))
                .thenReturn(List.of());

        when(selfAssessmentRepository.findByStudentId(1L))
                .thenReturn(List.of());

        assertFalse(service.isEligible(1L));
    }

    @Test
    void shouldRejectStudentWithIncompleteOnboarding() {

        List<SelfAssessment> assessments = createAssessments(7);

        when(academicRecordRepository.findByStudentId(1L))
                .thenReturn(List.of());

        when(selfAssessmentRepository.findByStudentId(1L))
                .thenReturn(assessments);

        assertFalse(service.isEligible(1L));
    }

    @Test
    void shouldRejectStudentWithDuplicateOnboardingSkills() {

        List<SelfAssessment> assessments =
                createAssessments(7);

        // add a repeated skill instead of the eighth skill
        assessments.add(assessments.get(0));

        when(academicRecordRepository.findByStudentId(1L))
                .thenReturn(List.of());

        when(selfAssessmentRepository.findByStudentId(1L))
                .thenReturn(assessments);

        assertFalse(service.isEligible(1L));
    }

    @Test
    void shouldRejectStudentWithMissingGradeAndNoOnboarding() {

        AcademicRecord record = mock(AcademicRecord.class);

        when(record.getGrade()).thenReturn(null);

        when(academicRecordRepository.findByStudentId(1L))
                .thenReturn(List.of(record));

        when(selfAssessmentRepository.findByStudentId(1L))
                .thenReturn(List.of());

        assertFalse(service.isEligible(1L));
    }

    @Test
    void shouldAcceptCompletedOnboardingWhenGradeIsMissing() {

        AcademicRecord record = mock(AcademicRecord.class);

        List<SelfAssessment> assessments = createAssessments(8);

        when(record.getGrade()).thenReturn(null);

        when(academicRecordRepository.findByStudentId(1L))
                .thenReturn(List.of(record));

        when(selfAssessmentRepository.findByStudentId(1L))
                .thenReturn(assessments);

        assertTrue(service.isEligible(1L));
    }

    private List<SelfAssessment> createAssessments(int count) {

        List<SelfAssessment> assessments = new ArrayList<>();

        for (long id = 1; id <= count; id++) {

            Skill skill = mock(Skill.class);
            SelfAssessment assessment = mock(SelfAssessment.class);

            when(skill.getId()).thenReturn(id);
            when(assessment.getSkill()).thenReturn(skill);

            assessments.add(assessment);
        }

        return assessments;
    }
}
