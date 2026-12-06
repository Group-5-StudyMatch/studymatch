
package upt.group5.studymatch.service;

import java.util.List;

import org.springframework.stereotype.Service;

import upt.group5.studymatch.dto.CompetencyScoreDTO;
import upt.group5.studymatch.model.StudentCompetencyVector;

@Service
public class StudentCompetencyVectorService {

    private final CompetencyScoreService competencyScoreService;

    public StudentCompetencyVectorService(
            CompetencyScoreService competencyScoreService) {

        this.competencyScoreService = competencyScoreService;
    }

    public StudentCompetencyVector buildVector(Long studentId) {

        // retrieve the existing competency scores
        List<CompetencyScoreDTO> competencies =
                competencyScoreService.calculateScores(studentId);

        if (competencies.size() != CourseSkillCatalog.SIZE) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,
                    "Configure eight course competencies before matching this student");
        }

        // extract the eight competency scores
        List<Double> scores = competencies.stream()
                .map(CompetencyScoreDTO::getScore)
                .toList();

        // build the vector used by the matching algorithm
        List<StudentCompetencyVector.SkillIdentity> skills = competencies.stream()
                .map(competency -> new StudentCompetencyVector.SkillIdentity(
                        competency.getSkillId(), competency.getSkillName()))
                .toList();

        return new StudentCompetencyVector(studentId, scores, skills);
    }
}
