package upt.group5.studymatch.service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import upt.group5.studymatch.dto.PasswordChangeRequestDTO;
import upt.group5.studymatch.dto.UserCreateRequestDTO;
import upt.group5.studymatch.dto.UserResponseDTO;
import upt.group5.studymatch.dto.UserUpdateRequestDTO;
import upt.group5.studymatch.model.Role;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.model.User;
import upt.group5.studymatch.repository.StudentRepository;
import upt.group5.studymatch.repository.UserRepository;

@Service
public class UserService {

    private static final int MIN_PASSWORD_LENGTH = 8;
    // BCrypt only uses the first 72 bytes of a password and rejects longer ones
    private static final int MAX_PASSWORD_BYTES = 72;
    // the name and email columns hold at most 255 characters
    private static final int MAX_TEXT_LENGTH = 255;
    // something@domain.tld, without spaces
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponseDTO::from)
                .toList();
    }

    @Transactional
    public UserResponseDTO createUser(UserCreateRequestDTO request) {

        if (request == null) {
            throw badRequest("Request body is required");
        }

        if (request.getName() == null || request.getName().isBlank()) {
            throw badRequest("Name is required");
        }

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw badRequest("Email is required");
        }

        validateLength(request.getName(), "Name");
        validateEmail(request.getEmail());

        validatePassword(request.getPassword());

        Role role = parseRole(request.getRole());
        Long studentId = request.getStudentId();

        // a student account needs a student record; the others must not have one
        if (role == Role.STUDENT) {
            if (studentId == null) {
                throw badRequest("studentId is required for STUDENT accounts");
            }
        } else if (studentId != null) {
            throw badRequest("studentId is only allowed for STUDENT accounts");
        }

        String email = request.getEmail().trim();

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A user with this email already exists"
            );
        }

        Student student = null;

        if (role == Role.STUDENT) {
            student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Student not found"
                    ));

            if (userRepository.existsByStudentId(studentId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "This student already has an account"
                );
            }
        }

        User user = new User(
                email,
                passwordEncoder.encode(request.getPassword()),
                role
        );
        user.setName(request.getName().trim());
        user.setStudent(student);

        // flush the insert to detect concurrent duplicate account creation
        try {
            return UserResponseDTO.from(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A user with this email already exists",
                    ex
            );
        }
    }

    @Transactional
    public UserResponseDTO updateUser(
            Long id,
            UserUpdateRequestDTO request,
            String currentUserEmail) {

        if (request == null) {
            throw badRequest("Request body is required");
        }

        User user = findUser(id);

        // validate everything first, then change the user
        if (request.getName() != null && request.getName().isBlank()) {
            throw badRequest("Name cannot be blank");
        }

        if (request.getName() != null) {
            validateLength(request.getName(), "Name");
        }

        Role newRole = null;

        if (request.getRole() != null) {
            newRole = parseRole(request.getRole());

            if (newRole == Role.STUDENT && user.getStudent() == null) {
                throw badRequest(
                        "A STUDENT account must be linked to a student");
            }
        }

        if (Boolean.FALSE.equals(request.getActive())
                && user.getEmail().equalsIgnoreCase(currentUserEmail)) {

            throw badRequest("You cannot deactivate your own account");
        }

        if (request.getName() != null) {
            user.setName(request.getName().trim());
        }

        if (newRole != null) {
            user.setRole(newRole);
            if (newRole != Role.TEACHER) user.getTeachingUnits().clear();

            // only student accounts are linked to a student record
            if (newRole != Role.STUDENT) {
                user.setStudent(null);
            }
        }

        if (request.getActive() != null) {
            user.setActive(request.getActive());
        }

        return UserResponseDTO.from(userRepository.save(user));
    }

    @Transactional
    public void changePassword(Long id, PasswordChangeRequestDTO request) {

        validatePassword(request == null ? null : request.getPassword());

        User user = findUser(id);

        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        userRepository.save(user);
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw badRequest(
                    "Password must have at least "
                            + MIN_PASSWORD_LENGTH + " characters");
        }

        // a longer password would make BCrypt fail with a 500 error
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw badRequest(
                    "Password can have at most "
                            + MAX_PASSWORD_BYTES + " characters");
        }
    }

    private void validateLength(String value, String field) {
        if (value.trim().length() > MAX_TEXT_LENGTH) {
            throw badRequest(
                    field + " can have at most "
                            + MAX_TEXT_LENGTH + " characters");
        }
    }

    private void validateEmail(String email) {
        String trimmed = email.trim();
        validateLength(trimmed, "Email");

        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw badRequest("Email is not valid");
        }
    }

    private Role parseRole(String role) {

        if (role == null || role.isBlank()) {
            throw badRequest("Role is required");
        }

        try {
            return Role.valueOf(role.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw badRequest("Invalid role");
        }
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}