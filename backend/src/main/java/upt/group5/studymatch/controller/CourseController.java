package upt.group5.studymatch.controller;

import jakarta.validation.Valid;
import upt.group5.studymatch.dto.CourseRequestDTO;
import upt.group5.studymatch.dto.CourseResponseDTO;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import upt.group5.studymatch.model.Course;
import upt.group5.studymatch.repository.CourseRepository;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseRepository courseRepository;

    public CourseController(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @PostMapping
    public ResponseEntity<CourseResponseDTO> createCourse(
            @Valid @RequestBody CourseRequestDTO request) {

        Course savedCourse = courseRepository.save(new Course(request.name()));
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(savedCourse));
    }

    @GetMapping
    public List<CourseResponseDTO> getAllCourses() {
        return courseRepository.findAll().stream().map(this::toDTO).toList();
    }
    private CourseResponseDTO toDTO(Course course) {
        return new CourseResponseDTO(course.getId(), course.getName());
    }
}
