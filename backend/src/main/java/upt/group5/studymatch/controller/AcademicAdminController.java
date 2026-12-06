package upt.group5.studymatch.controller;

import java.util.HashSet;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import upt.group5.studymatch.model.Role;
import upt.group5.studymatch.repository.*;

@RestController
@RequestMapping("/api/academic-admin")
@Transactional
public class AcademicAdminController {
    private final StudentRepository students;
    private final UserRepository users;
    private final CourseRepository courses;
    private final CourseUnitRepository units;

    public AcademicAdminController(StudentRepository students, UserRepository users,
            CourseRepository courses, CourseUnitRepository units) {
        this.students = students; this.users = users; this.courses = courses; this.units = units;
    }

    public record Enrollment(@NotNull @Positive Long courseId) {}
    public record TeachingAssignment(@NotNull List<@NotNull @Positive Long> courseUnitIds) {}
    public record Teacher(Long id, String name, String email, boolean active, List<Long> courseUnitIds) {}

    @PutMapping("/students/{id}/course")
    public void enroll(@PathVariable Long id, @Valid @RequestBody Enrollment request) {
        var student = students.findById(id).orElseThrow(() -> missing("Student"));
        var course = courses.findById(request.courseId()).orElseThrow(() -> missing("Course"));
        student.setCourse(course);
        students.save(student);
    }

    @PutMapping("/students/unassigned/course")
    public void enrollUnassigned(@Valid @RequestBody Enrollment request) {
        var course = courses.findById(request.courseId()).orElseThrow(() -> missing("Course"));
        var unassigned = students.findAll().stream().filter(s -> s.getCourse() == null).toList();
        unassigned.forEach(s -> s.setCourse(course));
        students.saveAll(unassigned);
    }

    @GetMapping("/teachers")
    @Transactional(readOnly = true)
    public List<Teacher> teachers() {
        return users.findAll().stream().filter(u -> u.getRole() == Role.TEACHER)
                .map(u -> new Teacher(u.getId(), u.getName(), u.getEmail(), u.isActive(),
                        u.getTeachingUnits().stream().map(unit -> unit.getId()).sorted().toList())).toList();
    }

    @PutMapping("/teachers/{id}/units")
    public void assign(@PathVariable Long id, @Valid @RequestBody TeachingAssignment request) {
        var teacher = users.findById(id).orElseThrow(() -> missing("User"));
        if (teacher.getRole() != Role.TEACHER) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not a teacher");
        var ids = new HashSet<>(request.courseUnitIds());
        var assigned = units.findAllById(ids);
        if (assigned.size() != ids.size()) throw missing("Course unit");
        teacher.setTeachingUnits(new HashSet<>(assigned));
        users.save(teacher);
    }

    private static ResponseStatusException missing(String what) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, what + " not found");
    }
}
