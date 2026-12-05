package upt.group5.studymatch.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import upt.group5.studymatch.dto.DevelopmentGoalRequestDTO;
import upt.group5.studymatch.dto.DevelopmentGoalResponseDTO;
import upt.group5.studymatch.model.DevelopmentGoal;
import upt.group5.studymatch.service.DevelopmentGoalService;

// who may call these endpoints is decided in SecurityConfig
@RestController
@RequestMapping("/api/students/{studentId}/goals")
public class DevelopmentGoalController {

    private final DevelopmentGoalService goalService;

    public DevelopmentGoalController(DevelopmentGoalService goalService) {
        this.goalService = goalService;
    }

    @GetMapping
    public List<DevelopmentGoalResponseDTO> getGoals(
            @PathVariable Long studentId) {

        return goalService.getGoals(studentId)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @PostMapping
    public ResponseEntity<DevelopmentGoalResponseDTO> addGoal(
            @PathVariable Long studentId,
            @RequestBody DevelopmentGoalRequestDTO request) {

        DevelopmentGoal goal = goalService.addGoal(
                studentId,
                request.getSkillId(),
                request.getTargetLevel()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toDTO(goal));
    }

    @DeleteMapping("/{goalId}")
    public ResponseEntity<Void> deleteGoal(
            @PathVariable Long studentId,
            @PathVariable Long goalId) {

        goalService.deleteGoal(studentId, goalId);

        return ResponseEntity.noContent().build();
    }

    private DevelopmentGoalResponseDTO toDTO(DevelopmentGoal goal) {

        return new DevelopmentGoalResponseDTO(
                goal.getId(),
                goal.getSkill().getId(),
                goal.getSkill().getName(),
                goal.getTargetLevel(),
                goal.getCreatedAt()
        );
    }
}
