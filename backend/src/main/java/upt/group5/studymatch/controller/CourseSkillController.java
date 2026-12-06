package upt.group5.studymatch.controller;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import upt.group5.studymatch.model.*;
import upt.group5.studymatch.repository.*;
import upt.group5.studymatch.service.AcademicScopeService;
import upt.group5.studymatch.service.CourseSkillCatalog;

@RestController
@Transactional
public class CourseSkillController {
    private final CourseRepository courses;
    private final StudentRepository students;
    private final SkillRepository skills;
    private final CourseUnitRepository units;
    private final CourseUnitSkillRepository mappings;
    private final AcademicScopeService scope;
    public CourseSkillController(CourseRepository courses, StudentRepository students,
            SkillRepository skills, CourseUnitRepository units, CourseUnitSkillRepository mappings,
            AcademicScopeService scope) {
        this.courses = courses; this.students = students; this.skills = skills;
        this.units = units; this.mappings = mappings; this.scope = scope;
    }
    public record SkillView(Long id, String name) {}
    public record CatalogueRequest(@NotNull @Size(min = 8, max = 8)
            List<@NotBlank @Size(max = 100) String> names) {}

    private Course course(Long id) {
        return courses.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
    }
    private List<SkillView> views(List<Skill> entries) {
        return entries.stream().map(s -> new SkillView(s.getId(), s.getName())).toList();
    }
    @GetMapping("/api/courses/{id}/skills")
    @Transactional(readOnly = true)
    public List<SkillView> courseSkills(@PathVariable Long id) {
        if (AcademicScopeService.isTeacher() && !scope.visibleCourseIds().contains(id)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Outside your assigned academic scope");
        }
        return views(CourseSkillCatalog.forCourse(course(id)));
    }
    @GetMapping("/api/students/{id}/skills")
    @Transactional(readOnly = true)
    public List<SkillView> studentSkills(@PathVariable Long id) {
        Student student = students.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        return views(student.getCourse() == null
                ? CourseSkillCatalog.legacy(skills.findAll(org.springframework.data.domain.Sort.by("id")))
                : CourseSkillCatalog.forCourse(student.getCourse()));
    }
    @PutMapping("/api/academic-admin/courses/{id}/skills")
    public List<SkillView> configure(@PathVariable Long id, @Valid @RequestBody CatalogueRequest request) {
        Course course = course(id);
        List<String> names = request.names().stream().map(String::strip).toList();
        Set<String> normalized = names.stream().map(n -> n.toLowerCase(Locale.ROOT)).collect(Collectors.toSet());
        if (normalized.size() != CourseSkillCatalog.SIZE || names.stream().anyMatch(String::isBlank)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose eight distinct skill names");
        }
        // No replacement of published axes: saved evidence and historic scores retain their meaning.
        if (!course.getSkills().isEmpty()) {
            Set<String> current = course.getSkills().stream().map(s -> s.getName().toLowerCase(Locale.ROOT)).collect(Collectors.toSet());
            if (!current.equals(normalized)) throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This course already has a published catalogue. Changing it requires an explicit evidence migration.");
            return views(CourseSkillCatalog.forCourse(course));
        }
        // Existing mappings must remain valid. Do not silently detach academic evidence.
        for (var unit : units.findAll()) {
            if (!unit.getCourse().getId().equals(id)) continue;
            for (var mapping : mappings.findByCourseUnitId(unit.getId())) {
                if (!normalized.contains(mapping.getSkill().getName().toLowerCase(Locale.ROOT))) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Include the existing mapped skill: " + mapping.getSkill().getName());
                }
            }
        }
        Set<Skill> selected = new HashSet<>();
        var existing = skills.findAll();
        for (String name : names) {
            Skill skill = existing.stream().filter(s -> s.getName().equalsIgnoreCase(name)).findFirst()
                    .orElseGet(() -> skills.save(new Skill(name)));
            selected.add(skill);
        }
        course.setSkills(selected);
        courses.save(course);
        return views(CourseSkillCatalog.forCourse(course));
    }
}
