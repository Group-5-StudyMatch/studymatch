package upt.group5.studymatch.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import upt.group5.studymatch.dto.CreateFormationRequest;
import upt.group5.studymatch.dto.FormationResponse;
import upt.group5.studymatch.dto.FormationSummaryResponse;
import upt.group5.studymatch.service.FormationService;

@RestController
@RequestMapping("/api/formations")
public class FormationController {

    @org.springframework.beans.factory.annotation.Autowired
    private upt.group5.studymatch.service.AcademicScopeService academicScope;

    @org.springframework.beans.factory.annotation.Autowired
    private upt.group5.studymatch.repository.StudentRepository studentRepository;
    private final FormationService formationService;

    public FormationController(FormationService formationService) {
        this.formationService = formationService;
    }

    // creates a formation with the selected students
    @PostMapping
    public ResponseEntity<FormationResponse> createFormation(
            @Valid @RequestBody CreateFormationRequest request,
            Authentication authentication) {

        academicScope.requireSelection(request.getStudentIds());
        String creatorEmail = authentication != null
                ? authentication.getName()
                : null;

        FormationResponse response =
                formationService.createFormation(
                        request,
                        creatorEmail
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // generates groups for an existing formation
    @PostMapping("/{formationId}/generate")
    public ResponseEntity<FormationResponse> generateFormation(
            @PathVariable("formationId") Long formationId) {

        academicScope.requireComparableFormation(formationId);
        FormationResponse response =
                formationService.generateFormation(formationId);

        return ResponseEntity.ok(response);
    }

    // retrieves all existing formations
    @GetMapping
    public ResponseEntity<List<FormationSummaryResponse>> getFormations() {

        return ResponseEntity.ok(formationService.getFormations().stream()
                .filter(f -> academicScope.canAccessFormation(f.getId())).toList());
    }

    // Preview eligibility with the same rule used by group generation.
    @GetMapping("/eligibility")
    public ResponseEntity<List<Long>> getEligibleStudentIds() {
        var eligible = formationService.getEligibleStudentIds();
        if (upt.group5.studymatch.service.AcademicScopeService.isTeacher()) {
            var visible = academicScope.visibleStudents(studentRepository.findAll()).stream()
                    .map(upt.group5.studymatch.model.Student::getId).collect(java.util.stream.Collectors.toSet());
            eligible = eligible.stream().filter(visible::contains).toList();
        }
        return ResponseEntity.ok(eligible);
    }

    // retrieves a formation with its groups and members
    @GetMapping("/{formationId}")
    public ResponseEntity<FormationResponse> getFormation(
            @PathVariable("formationId") Long formationId) {

        academicScope.requireFormation(formationId);
        return ResponseEntity.ok(formationService.getFormation(formationId));
    }
}