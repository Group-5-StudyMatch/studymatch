package upt.group5.studymatch.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import upt.group5.studymatch.dto.GroupAdjustmentResponse;
import upt.group5.studymatch.dto.MoveStudentRequest;
import upt.group5.studymatch.dto.SwapStudentsRequest;
import upt.group5.studymatch.service.GroupAdjustmentService;

// manual adjustments of the groups of a formation (ADMIN and TEACHER only,
// see SecurityConfig)
@RestController
@RequestMapping("/api/formations/{formationId}/groups")
public class GroupAdjustmentController {

    @org.springframework.beans.factory.annotation.Autowired
    private upt.group5.studymatch.service.AcademicScopeService academicScope;

    private final GroupAdjustmentService adjustmentService;

    public GroupAdjustmentController(GroupAdjustmentService adjustmentService) {
        this.adjustmentService = adjustmentService;
    }

    // moves a student to another group
    @PostMapping("/move")
    public ResponseEntity<GroupAdjustmentResponse> moveStudent(
            @PathVariable("formationId") Long formationId,
            @Valid @RequestBody MoveStudentRequest request) {

        academicScope.requireComparableFormation(formationId);
        return ResponseEntity.ok(
                adjustmentService.moveStudent(formationId, request));
    }

    // swaps two students between two groups
    @PostMapping("/swap")
    public ResponseEntity<GroupAdjustmentResponse> swapStudents(
            @PathVariable("formationId") Long formationId,
            @Valid @RequestBody SwapStudentsRequest request) {

        academicScope.requireComparableFormation(formationId);
        return ResponseEntity.ok(
                adjustmentService.swapStudents(formationId, request));
    }
}