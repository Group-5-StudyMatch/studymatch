package upt.group5.studymatch.service;

import java.util.List;

import org.springframework.stereotype.Service;

import upt.group5.studymatch.model.SelfAssessment;
import upt.group5.studymatch.repository.AcademicRecordRepository;
import upt.group5.studymatch.repository.SelfAssessmentRepository;

@Service
public class StudentEligibilityService {

    private static final int REQUIRED_COMPETENCIES = 8;

    private final AcademicRecordRepository academicRecordRepository;
    private final SelfAssessmentRepository selfAssessmentRepository;

    public StudentEligibilityService(
            AcademicRecordRepository academicRecordRepository,
            SelfAssessmentRepository selfAssessmentRepository) {

        this.academicRecordRepository = academicRecordRepository;
        this.selfAssessmentRepository = selfAssessmentRepository;
    }

    public boolean isEligible(Long studentId) {

        // students with academic grades are eligible
        boolean hasAcademicRecords = academicRecordRepository
                .findByStudentId(studentId)
                .stream()
                .anyMatch(record -> record.getGrade() != null);

        if (hasAcademicRecords) {
            return true;
        }

        // check whether the student has completed onboarding
        List<SelfAssessment> assessments =
                selfAssessmentRepository.findByStudentId(studentId);

        long distinctSkills = assessments.stream()
                .map(assessment -> assessment.getSkill().getId())
                .distinct()
                .count();

        return distinctSkills == REQUIRED_COMPETENCIES;
    }
}
