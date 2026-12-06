package upt.group5.studymatch.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.data.domain.Sort;
import upt.group5.studymatch.model.Skill;
import upt.group5.studymatch.repository.SkillRepository;

import upt.group5.studymatch.dto.CompetencyScoreDTO;
import upt.group5.studymatch.model.AcademicRecord;
import upt.group5.studymatch.model.CompetencyScoreSource;
import upt.group5.studymatch.model.CourseUnitSkill;
import upt.group5.studymatch.model.SelfAssessment;
import upt.group5.studymatch.repository.AcademicRecordRepository;
import upt.group5.studymatch.repository.CourseUnitSkillRepository;
import upt.group5.studymatch.repository.SelfAssessmentRepository;
import upt.group5.studymatch.repository.StudentRepository;

@Service
public class CompetencyScoreService {

    private final AcademicRecordRepository academicRecordRepository;
    private final CourseUnitSkillRepository courseUnitSkillRepository;
    private final StudentRepository studentRepository;
    private final SelfAssessmentRepository selfAssessmentRepository;
    private final SkillRepository skillRepository;

    public CompetencyScoreService(
            AcademicRecordRepository academicRecordRepository,
            CourseUnitSkillRepository courseUnitSkillRepository,
            StudentRepository studentRepository,
            SelfAssessmentRepository selfAssessmentRepository,
            SkillRepository skillRepository) {

        this.academicRecordRepository = academicRecordRepository;
        this.courseUnitSkillRepository = courseUnitSkillRepository;
        this.studentRepository = studentRepository;
        this.selfAssessmentRepository = selfAssessmentRepository;
        this.skillRepository = skillRepository;
    }

    public List<CompetencyScoreDTO> calculateScores(Long studentId) {

        // Check if student exists
        if (!studentRepository.existsById(studentId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Student not found"
            );
        }

        var student = studentRepository.findById(studentId).orElse(null);
        var course = student == null ? null : student.getCourse();
        // Enrolled students use only their course catalogue. Legacy unassigned records remain readable.
        List<Skill> catalogue = course == null
                ? CourseSkillCatalog.legacy(skillRepository.findAll(Sort.by("id")))
                : CourseSkillCatalog.forCourse(course);
        if (course != null && catalogue.size() != CourseSkillCatalog.SIZE) return List.of();

        // Get all academic records
        List<AcademicRecord> records =
                academicRecordRepository.findByStudentId(studentId);

        // Group grades by course unit
        Map<Long, List<Integer>> gradesByCourseUnit = new HashMap<>();

        for (AcademicRecord record : records) {
            if (course != null && !CourseSkillCatalog.academicEvidence(course, record)) continue;

            Long courseUnitId = record.getCourseUnit().getId();

            gradesByCourseUnit
                    .computeIfAbsent(courseUnitId, id -> new ArrayList<>())
                    .add(record.getGrade());
        }

        // Calculate weighted academic scores
        Map<Long, Double> weightedSums = new HashMap<>();
        Map<Long, Double> totalWeights = new HashMap<>();
        Map<Long, String> skillNames = new HashMap<>();

        for (Map.Entry<Long, List<Integer>> entry :
                gradesByCourseUnit.entrySet()) {

            Long courseUnitId = entry.getKey();
            List<Integer> grades = entry.getValue();

            double averageGrade = grades.stream()
                    .mapToInt(Integer::intValue)
                    .average()
                    .orElse(0.0);

            List<CourseUnitSkill> mappings =
                    courseUnitSkillRepository.findByCourseUnitId(courseUnitId);

            for (CourseUnitSkill mapping : mappings) {

                Long skillId = mapping.getSkill().getId();
                String skillName = mapping.getSkill().getName();
                double weight = mapping.getWeight();

                weightedSums.merge(
                        skillId,
                        (averageGrade / 20.0) * weight,
                        Double::sum
                );

                totalWeights.merge(skillId, weight, Double::sum);
                skillNames.put(skillId, skillName);
            }
        }

        // Store results by skill ID to avoid duplicates
        Map<Long, CompetencyScoreDTO> results = new HashMap<>();

        // Add academic scores first
        for (Long skillId : weightedSums.keySet()) {

            double totalWeight = totalWeights.get(skillId);

            if (totalWeight <= 0.0) {
                continue;
        }
        double score = weightedSums.get(skillId) / totalWeight;

            results.put(skillId, new CompetencyScoreDTO(
                    skillId,
                    skillNames.get(skillId),
                    score,
                    CompetencyScoreSource.ACADEMIC
            ));
        }

        // Get initial self-assessment answers
        List<SelfAssessment> assessments =
                selfAssessmentRepository.findByStudentId(studentId);

        for (SelfAssessment assessment : assessments) {

            Long skillId = assessment.getSkill().getId();

            // Academic scores have priority
            if (!results.containsKey(skillId)) {

                double score = assessment.getLevel() / 3.0;

                results.put(skillId, new CompetencyScoreDTO(
                        skillId,
                        assessment.getSkill().getName(),
                        score,
                        CompetencyScoreSource.SELF_ASSESSMENT
                ));
            }
        }

        // Include all predefined skills, even without evidence
        List<CompetencyScoreDTO> allScores = new ArrayList<>();

        for (Skill skill : catalogue) {

                if (results.containsKey(skill.getId())) {

                        allScores.add(results.get(skill.getId()));

                } else {

                        allScores.add(new CompetencyScoreDTO(
                                skill.getId(),
                                skill.getName(),
                                null,
                                null
                        ));
                }
        }

        return allScores;
    }
}
