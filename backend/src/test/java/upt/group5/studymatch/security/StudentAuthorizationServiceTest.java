package upt.group5.studymatch.security;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import upt.group5.studymatch.model.Role;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.model.User;
import upt.group5.studymatch.repository.UserRepository;

class StudentAuthorizationServiceTest {

    private UserRepository userRepository;
    private StudentAuthorizationService authorizationService;
    private upt.group5.studymatch.service.AcademicScopeService scope;

    // prepare the repository and service before each test
    @BeforeEach
    void setUp() {

        // mock the repository to avoid accessing the database
        userRepository = mock(UserRepository.class);

        authorizationService =
            new StudentAuthorizationService(userRepository, scope = mock(upt.group5.studymatch.service.AcademicScopeService.class));
    }

    // create an authenticated user with the required role
    private Authentication createAuthentication(
            Role role, Long studentId, boolean active) {

        User user = new User(
            "test@example.com",
            "passwordHash",
            role
        );

        // define if the user account is active
        user.setActive(active);

        // associate a student with the user if an id is provided
        if (studentId != null) {
            Student student = new Student(
                "12345",
                "Test Student",
                "student@example.com"
            );

            student.setId(studentId);
            user.setStudent(student);
        }

        // simulate finding the user by email in the repository
        when(userRepository.findByEmail(user.getEmail()))
            .thenReturn(Optional.of(user));

        // simulate an authenticated user without generating a jwt
        return new UsernamePasswordAuthenticationToken(
            user.getEmail(),
            null,
            List.of()
        );
    }

    // verify that an admin can access any student
    @Test
    void adminCanAccessAnyStudent() {
        Authentication authentication =
            createAuthentication(Role.ADMIN, null, true);

        assertTrue(
            authorizationService.canAccessStudent(authentication, 1L)
        );
    }

    // A teacher without assignments cannot read a student.
    @Test
    void unassignedTeacherCannotAccessStudent() {
        Authentication authentication =
            createAuthentication(Role.TEACHER, null, true);

        assertFalse(authorizationService.canAccessStudent(authentication, 1L));
    }

    // verify that a student can access their own records
    @Test
    void studentCanAccessOwnRecords() {
        Authentication authentication =
            createAuthentication(Role.STUDENT, 1L, true);

        // the authenticated student id matches the requested id
        assertTrue(
            authorizationService.canAccessStudent(authentication, 1L)
        );
    }

    // prevent students from accessing other student records
    @Test
    void studentCannotAccessOtherStudentRecords() {
        Authentication authentication =
            createAuthentication(Role.STUDENT, 1L, true);

        // the requested id belongs to a different student
        assertFalse(
            authorizationService.canAccessStudent(authentication, 2L)
        );
    }

    // deny access when the user has no associated student
    @Test
    void studentWithoutAssociationCannotAccessRecords() {
        Authentication authentication =
            createAuthentication(Role.STUDENT, null, true);

        assertFalse(
            authorizationService.canAccessStudent(authentication, 1L)
        );
    }

    // deny access to inactive user accounts
    @Test
    void inactiveUserCannotAccessRecords() {
        Authentication authentication =
            createAuthentication(Role.STUDENT, 1L, false);

        assertFalse(
            authorizationService.canAccessStudent(authentication, 1L)
        );
    }

    // deny access when there is no authenticated user
    @Test
    void unauthenticatedUserCannotAccessRecords() {
        assertFalse(
            authorizationService.canAccessStudent(null, 1L)
        );
    }

    // verify that the student is the owner of the requested resource
    @Test
    void studentIsOwnerOfOwnRecords() {
        Authentication authentication =
            createAuthentication(Role.STUDENT, 1L, true);

        assertTrue(
            authorizationService.isOwnStudent(authentication, 1L)
        );
    }

    // verify that a student is not the owner of another student resource
    @Test
    void studentIsNotOwnerOfOtherRecords() {
        Authentication authentication =
            createAuthentication(Role.STUDENT, 1L, true);

        assertFalse(
            authorizationService.isOwnStudent(authentication, 2L)
        );
    }

    // verify that admins cannot perform student-only operations
    @Test
    void adminIsNotStudentOwner() {
        Authentication authentication =
            createAuthentication(Role.ADMIN, null, true);

        assertFalse(
            authorizationService.isOwnStudent(authentication, 1L)
        );
    }

    // verify that teachers cannot perform student-only operations
    @Test
    void teacherIsNotStudentOwner() {
        Authentication authentication =
            createAuthentication(Role.TEACHER, null, true);

        assertFalse(
            authorizationService.isOwnStudent(authentication, 1L)
        );
    }
}
