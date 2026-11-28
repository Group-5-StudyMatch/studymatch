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

    public StudentAuthorizationService(UserRepository userRepository) {
        this.userRepository = userRepository;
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

        // admins and teachers can access any student
        if (user.getRole() == Role.ADMIN || user.getRole() == Role.TEACHER) {
            return true;
        }

        // students can only access their own records
        return user.getRole() == Role.STUDENT
                && user.getStudent() != null
                && studentId.equals(user.getStudent().getId());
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
