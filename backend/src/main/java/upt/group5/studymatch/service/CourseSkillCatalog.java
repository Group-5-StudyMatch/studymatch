package upt.group5.studymatch.service;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import upt.group5.studymatch.model.Course;
import upt.group5.studymatch.model.Skill;
import upt.group5.studymatch.model.AcademicRecord;
import upt.group5.studymatch.model.SelfAssessment;

/** Exactly eight axes, always sorted by persistent skill ID. */
public final class CourseSkillCatalog {
    public static final int SIZE = 8;
    public static final Set<String> LEGACY_NAMES = Set.of(
            "Programming", "Mathematics", "Digital Systems", "Electronics",
            "Computer Architecture", "Algorithms", "Development Tools", "Networking");
    private CourseSkillCatalog() {}

    public static List<Skill> forCourse(Course course) {
        if (course == null) return List.of();
        return course.getSkills().stream().sorted(Comparator.comparing(Skill::getId)).toList();
    }

    // Old, not-yet-enrolled students keep their original technical catalogue.
    // Exactly-eight legacy catalogues also remain compatible with existing installations.
    public static List<Skill> legacy(List<Skill> all) {
        if (all.size() == SIZE) return all;
        return all.stream().filter(s -> s.getName() != null && LEGACY_NAMES.contains(s.getName())).toList();
    }

    public static Set<Long> ids(Course course) {
        return forCourse(course).stream().map(Skill::getId).collect(Collectors.toSet());
    }

    public static boolean academicEvidence(Course course, AcademicRecord record) {
        return record.getGrade() != null && (course == null ||
                (record.getCourseUnit() != null && record.getCourseUnit().getCourse() != null &&
                course.getId().equals(record.getCourseUnit().getCourse().getId())));
    }

    public static boolean complete(Course course, List<SelfAssessment> assessments) {
        var assessed = assessments.stream().map(a -> a.getSkill().getId()).collect(Collectors.toSet());
        if (course == null) return assessed.size() == SIZE;
        var required = ids(course);
        return required.size() == SIZE && assessed.containsAll(required);
    }
}
