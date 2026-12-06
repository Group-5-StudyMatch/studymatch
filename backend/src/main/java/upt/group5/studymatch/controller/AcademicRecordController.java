package upt.group5.studymatch.controller;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import upt.group5.studymatch.dto.AcademicRecordRequestDTO;
import upt.group5.studymatch.dto.AcademicRecordResponseDTO;
import upt.group5.studymatch.model.AcademicRecord;
import upt.group5.studymatch.service.AcademicRecordService;

@RestController
@RequestMapping("/api/students/{studentId}/academic-records")
public class AcademicRecordController {

    @org.springframework.beans.factory.annotation.Autowired
    private upt.group5.studymatch.service.AcademicScopeService academicScope;

    private final AcademicRecordService academicRecordService;

    public AcademicRecordController(
            AcademicRecordService academicRecordService) {
        this.academicRecordService = academicRecordService;
    }

    @PostMapping
    public ResponseEntity<AcademicRecordResponseDTO> addAcademicRecord(
            @PathVariable Long studentId,
            @Valid @RequestBody AcademicRecordRequestDTO request) {

        if (upt.group5.studymatch.service.AcademicScopeService.isTeacher()) {
            academicScope.requireGrade(studentId, request.getCourseUnitId());
        }
        AcademicRecord record = academicRecordService.addAcademicRecord(
            studentId,
            request.getCourseUnitId(),
            request.getAssessmentName(),
            request.getGrade()
        );

        AcademicRecordResponseDTO response = new AcademicRecordResponseDTO(
            record.getId(),
            record.getStudent().getId(),
            record.getCourseUnit().getId(),
            record.getAssessmentName(),
            record.getGrade(),
            record.getCourseUnit().getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    
    @GetMapping
    public List<AcademicRecordResponseDTO> getAcademicRecords(
            @PathVariable Long studentId) {

        return academicRecordService
            .getAcademicRecordsByStudent(studentId)
            .stream()
            .map(record -> new AcademicRecordResponseDTO(
                record.getId(),
                record.getStudent().getId(),
                record.getCourseUnit().getId(),
                record.getAssessmentName(),
                record.getGrade(),
                record.getCourseUnit().getName()
            ))
            .toList();
    }

}
