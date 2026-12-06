package upt.group5.studymatch.controller;

import jakarta.validation.Valid;
import upt.group5.studymatch.dto.CourseUnitRequestDTO;
import upt.group5.studymatch.dto.CourseUnitResponseDTO;
import upt.group5.studymatch.dto.CourseResponseDTO;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import upt.group5.studymatch.model.Course;
import upt.group5.studymatch.model.CourseUnit;
import upt.group5.studymatch.repository.CourseRepository;
import upt.group5.studymatch.repository.CourseUnitRepository;

@RestController
@RequestMapping("/api/course-units")
public class CourseUnitController {

    @org.springframework.beans.factory.annotation.Autowired
    private upt.group5.studymatch.service.AcademicScopeService academicScope;

    private final CourseUnitRepository courseUnitRepository;
    private final CourseRepository courseRepository;

    public CourseUnitController(
            CourseUnitRepository courseUnitRepository,
            CourseRepository courseRepository) {

        this.courseUnitRepository = courseUnitRepository;
        this.courseRepository = courseRepository;
    }

    @PostMapping
    public ResponseEntity<CourseUnitResponseDTO> createCourseUnit(
            @Valid @RequestBody CourseUnitRequestDTO request) {

        Course course = courseRepository.findById(request.courseId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Course not found"
            ));

        CourseUnit courseUnit = new CourseUnit(
            request.name(),
            course
        );

        CourseUnit saved = courseUnitRepository.save(courseUnit);

        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    @GetMapping
    public List<CourseUnitResponseDTO> getAllCourseUnits() {
        var units = courseUnitRepository.findAll();
        if (upt.group5.studymatch.service.AcademicScopeService.isTeacher()) {
            var allowed = academicScope.visibleUnitIds();
            units = units.stream().filter(u -> allowed.contains(u.getId())).toList();
        }
        return units.stream().map(this::toDTO).toList();
    }

    private CourseUnitResponseDTO toDTO(CourseUnit unit) {
        Course course = unit.getCourse();
        return new CourseUnitResponseDTO(unit.getId(), unit.getName(),
                new CourseResponseDTO(course.getId(), course.getName()));
    }
}
