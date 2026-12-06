package upt.group5.studymatch.service;

import java.util.List;

import org.springframework.stereotype.Service;

import upt.group5.studymatch.model.SelfAssessment;
import upt.group5.studymatch.repository.AcademicRecordRepository;
import upt.group5.studymatch.repository.SelfAssessmentRepository;
import upt.group5.studymatch.repository.StudentRepository;

@Service
public class StudentEligibilityService {

    static final int REQUIRED_COMPETENCIES = 8;

    private final AcademicRecordRepository academicRecordRepository;
    private final SelfAssessmentRepository selfAssessmentRepository;
    private final StudentRepository studentRepository;

    public StudentEligibilityService(
            AcademicRecordRepository academicRecordRepository,
            SelfAssessmentRepository selfAssessmentRepository, StudentRepository studentRepository) {

        this.academicRecordRepository = academicRecordRepository;
        this.selfAssessmentRepository = selfAssessmentRepository;
        this.studentRepository = studentRepository;
    }

    public boolean isEligible(Long studentId) {

        var student = studentRepository.findById(studentId).orElse(null);
        var course = student == null ? null : student.getCourse();
        if (course != null && CourseSkillCatalog.ids(course).size() != REQUIRED_COMPETENCIES) return false;

        // students with academic grades are eligible
        boolean hasAcademicRecords = academicRecordRepository
                .findByStudentId(studentId)
                .stream()
                .anyMatch(record -> CourseSkillCatalog.academicEvidence(course, record));

        if (hasAcademicRecords) {
            return true;
        }

        // check whether the student has completed onboarding
        List<SelfAssessment> assessments =
                selfAssessmentRepository.findByStudentId(studentId);

        return CourseSkillCatalog.complete(course, assessments);
    }
}
