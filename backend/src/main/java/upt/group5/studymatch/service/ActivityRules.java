package upt.group5.studymatch.service;

import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import upt.group5.studymatch.model.*;

/** Shared subject and cohort checks for new and existing projects. */
public final class ActivityRules {
    private ActivityRules() {}

    public static void requireUnitAccess(User user, CourseUnit unit) {
        if (user == null || !user.isActive() || (user.getRole() != Role.ADMIN
                && (user.getRole() != Role.TEACHER || user.getTeachingUnits().stream()
                .noneMatch(u -> Objects.equals(u.getId(), unit.getId()))))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not assigned to this curricular unit");
        }
    }

    public static void requireCohort(List<Student> students, CourseUnit unit) {
        if (students.isEmpty() || students.stream().anyMatch(s -> s.getCourse() == null
                || !Objects.equals(s.getCourse().getId(), unit.getCourse().getId()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "All selected students must belong to the curricular unit's degree");
        }
    }
}
