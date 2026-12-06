package upt.group5.studymatch.controller;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;

import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import upt.group5.studymatch.dto.StudentPersonalUpdateDTO;
import upt.group5.studymatch.dto.StudentRequestDTO;
import upt.group5.studymatch.dto.StudentResponseDTO;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.service.StudentService;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    @org.springframework.beans.factory.annotation.Autowired
    private upt.group5.studymatch.service.AcademicScopeService academicScope;

    private final StudentService studentService;
    private final Validator validator;

    @Value("${app.security.enabled:false}")
    private boolean securityEnabled;

    public StudentController(StudentService studentService, Validator validator) {
        this.studentService = studentService;
        this.validator = validator;
    }

    // create a student
    @PostMapping
    public ResponseEntity<StudentResponseDTO> createStudent(
            @Valid @RequestBody StudentRequestDTO request) {

        Student student = new Student(
            request.getInstitutionalNumber(),
            request.getName(),
            request.getEmail()
        );

        Student createdStudent = studentService.createStudent(student);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(toDTO(createdStudent));
    }

    // get all students
    @GetMapping
    public List<StudentResponseDTO> getAllStudents() {
        return (upt.group5.studymatch.service.AcademicScopeService.isTeacher() ? academicScope.visibleStudents(studentService.getAllStudents()) : studentService.getAllStudents())
            .stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    // find student by id
    @GetMapping("/{id}")
    public StudentResponseDTO getStudentById(@PathVariable Long id) {
        Student student = studentService.getStudentById(id);

        return toDTO(student);
    }

    // update student information based on the authenticated role
    @PutMapping("/{id}")
    public StudentResponseDTO updateStudent(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {

        boolean isAdmin = authentication != null
            && authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN")
                );

        boolean isStudent = authentication != null
            && authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_STUDENT")
                );

        // allow full updates for admins or when security is disabled
        if (!securityEnabled || isAdmin) {

            StudentRequestDTO dto = new StudentRequestDTO();

            dto.setInstitutionalNumber(
                getStringField(request, "institutionalNumber")
            );
            dto.setName(getStringField(request, "name"));
            dto.setEmail(getStringField(request, "email"));

            validate(dto);

            Student student = new Student(
                dto.getInstitutionalNumber(),
                dto.getName(),
                dto.getEmail()
            );

            Student updatedStudent =
                studentService.updateStudent(id, student);

            return toDTO(updatedStudent);
        }

        // allow students to update only their name
        if (isStudent) {

            // reject fields that students are not allowed to modify
            for (String field : request.keySet()) {
                if (!field.equals("name")) {
                    throw new AccessDeniedException(
                        "Students can only update their name"
                    );
                }
            }

            StudentPersonalUpdateDTO dto =
                new StudentPersonalUpdateDTO();

            dto.setName(getStringField(request, "name"));
            validate(dto);

            Student updatedStudent =
                studentService.updatePersonalInformation(
                    id,
                    dto.getName()
                );

            return toDTO(updatedStudent);
        }

        throw new AccessDeniedException("Access denied");
    }

    // return a forbidden response with a custom error message
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(
            AccessDeniedException exception) {

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(Map.of(
                "status", HttpStatus.FORBIDDEN.value(),
                "message", exception.getMessage()
            ));
    }

    private <T> void validate(T dto) {
        var violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }

    // validate the type of a received field
    private String getStringField(
            Map<String, Object> request,
            String field) {

        Object value = request.get(field);

        if (value == null) {
            return null;
        }

        if (!(value instanceof String)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid value for field: " + field
            );
        }

        return (String) value;
    }

    // convert student to response dto
    private StudentResponseDTO toDTO(Student student) {
        StudentResponseDTO dto = new StudentResponseDTO(
            student.getId(), student.getInstitutionalNumber(), student.getName(), student.getEmail());
        if (student.getCourse() != null) dto.setCourse(student.getCourse().getId(), student.getCourse().getName());
        return dto;
    }
}