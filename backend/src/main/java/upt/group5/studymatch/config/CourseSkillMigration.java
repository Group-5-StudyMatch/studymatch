package upt.group5.studymatch.config;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import upt.group5.studymatch.model.Skill;
import upt.group5.studymatch.repository.*;
import upt.group5.studymatch.service.CourseSkillCatalog;

@Component
@Profile("!test")
public class CourseSkillMigration {
    private final CourseRepository courses;
    private final SkillRepository skills;
    private final CourseUnitRepository units;
    private final CourseUnitSkillRepository mappings;
    public CourseSkillMigration(CourseRepository courses, SkillRepository skills,
            CourseUnitRepository units, CourseUnitSkillRepository mappings) {
        this.courses = courses; this.skills = skills; this.units = units; this.mappings = mappings;
    }
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void migrate() {
        Set<Skill> legacy = skills.findAll().stream()
                .filter(s -> CourseSkillCatalog.LEGACY_NAMES.contains(s.getName())).collect(Collectors.toSet());
        if (legacy.size() != CourseSkillCatalog.SIZE) return;
        Set<Long> ids = legacy.stream().map(Skill::getId).collect(Collectors.toSet());
        var allUnits = units.findAll();
        for (var course : courses.findAll()) {
            if (!course.getSkills().isEmpty()) continue;
            Set<Long> mapped = new HashSet<>();
            for (var unit : allUnits) {
                if (unit.getCourse().getId().equals(course.getId())) {
                    mappings.findByCourseUnitId(unit.getId()).forEach(m -> mapped.add(m.getSkill().getId()));
                }
            }
            // Migrate the two known demo degrees or a course already mapping all eight legacy skills.
            boolean known = Set.of("Computer Engineering", "Computer Networks and Systems").contains(course.getName());
            if ((known || mapped.equals(ids)) && ids.containsAll(mapped)) {
                course.setSkills(legacy);
                courses.save(course);
            }
        }
    }
}
