package upt.group5.studymatch.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import upt.group5.studymatch.model.Role;
import upt.group5.studymatch.model.User;
import upt.group5.studymatch.repository.UserRepository;

@Service
public class StudentAuthorizationService {

    private final UserRepository userRepository;
    private final upt.group5.studymatch.service.AcademicScopeService academicScope;

    public StudentAuthorizationService(UserRepository userRepository,
            upt.group5.studymatch.service.AcademicScopeService academicScope) {
        this.userRepository = userRepository;
        this.academicScope = academicScope;
    }

    @Transactional(readOnly = true)
    public boolean canAccessStudent(Authentication authentication, Long studentId) {

        if (authentication == null || !authentication.isAuthenticated()
                || studentId == null) {
            return false;
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElse(null);

        if (user == null || !user.isActive()) {
            return false;
        }

        if (user.getRole() == Role.ADMIN) return true;
        if (user.getRole() == Role.TEACHER) return academicScope.canSee(user, studentId);

        // students can only access their own records
        return user.getRole() == Role.STUDENT
                && user.getStudent() != null
                && studentId.equals(user.getStudent().getId());
    }

    @Transactional(readOnly = true)
    public boolean canMapCourseUnit(Authentication authentication, Long unitId) {
        if (authentication == null || !authentication.isAuthenticated() || unitId == null) return false;
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) return true;
        return authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER"))
                && userRepository.findByEmail(authentication.getName()).filter(u -> u.isActive() && u.getRole() == Role.TEACHER)
                .map(u -> u.getTeachingUnits().stream().anyMatch(unit -> unitId.equals(unit.getId()))).orElse(false);
    }

    @Transactional(readOnly = true)
    public boolean isOwnStudent(Authentication authentication, Long studentId) {

        if (authentication == null || !authentication.isAuthenticated()
                || studentId == null) {
            return false;
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElse(null);

        return user != null
                && user.isActive()
                && user.getRole() == Role.STUDENT
                && user.getStudent() != null
                && studentId.equals(user.getStudent().getId());
    }
}
