package upt.group5.studymatch.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import upt.group5.studymatch.dto.DashboardStatsResponse;
import upt.group5.studymatch.repository.AcademicRecordRepository;
import upt.group5.studymatch.repository.FormationRepository;
import upt.group5.studymatch.repository.SelfAssessmentRepository;
import upt.group5.studymatch.repository.StudentRepository;
import upt.group5.studymatch.repository.StudyGroupRepository;

@Service
public class StatsService {

    private final StudentRepository studentRepository;
    private final AcademicRecordRepository academicRecordRepository;
    private final SelfAssessmentRepository selfAssessmentRepository;
    private final FormationRepository formationRepository;
    private final StudyGroupRepository studyGroupRepository;

    public StatsService(
            StudentRepository studentRepository,
            AcademicRecordRepository academicRecordRepository,
            SelfAssessmentRepository selfAssessmentRepository,
            FormationRepository formationRepository,
            StudyGroupRepository studyGroupRepository) {

        this.studentRepository = studentRepository;
        this.academicRecordRepository = academicRecordRepository;
        this.selfAssessmentRepository = selfAssessmentRepository;
        this.formationRepository = formationRepository;
        this.studyGroupRepository = studyGroupRepository;
    }

    // the numbers are calculated from the database on every call
    @Transactional(readOnly = true)
    public DashboardStatsResponse getStats() {

        long totalStudents = studentRepository.count();

        // sets guarantee that a student is counted only once
        Set<Long> withAcademicRecords = new HashSet<>(
                academicRecordRepository.findDistinctStudentIds()
        );

        Set<Long> withCompletedSelfAssessment = new HashSet<>(
                selfAssessmentRepository.findStudentIdsWithAllSkills(
                        StudentEligibilityService.REQUIRED_COMPETENCIES
                )
        );

        // For enrolled students use the current course, not just the global count of eight answers.
        for (var student : studentRepository.findAll()) {
            if (student.getCourse() == null) continue;
            var course = student.getCourse();
            Long id = student.getId();
            if (CourseSkillCatalog.ids(course).size() != CourseSkillCatalog.SIZE) {
                withAcademicRecords.remove(id);
                withCompletedSelfAssessment.remove(id);
                continue;
            }
            if (academicRecordRepository.findByStudentId(id).stream().anyMatch(r -> CourseSkillCatalog.academicEvidence(course, r))) {
                withAcademicRecords.add(id);
            } else withAcademicRecords.remove(id);
            if (CourseSkillCatalog.complete(course, selfAssessmentRepository.findByStudentId(id))) {
                withCompletedSelfAssessment.add(id);
            } else withCompletedSelfAssessment.remove(id);
        }

        // same rule as StudentEligibilityService: academic records
        // or a completed self-assessment make a student eligible
        Set<Long> eligible = new HashSet<>(withAcademicRecords);
        eligible.addAll(withCompletedSelfAssessment);

        return new DashboardStatsResponse(
                totalStudents,
                withAcademicRecords.size(),
                withCompletedSelfAssessment.size(),
                eligible.size(),
                totalStudents - eligible.size(),
                formationRepository.count(),
                studyGroupRepository.count()
        );
    }
}