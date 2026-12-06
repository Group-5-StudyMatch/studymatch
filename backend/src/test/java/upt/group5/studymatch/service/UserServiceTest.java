package upt.group5.studymatch.service;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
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

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private static final String ADMIN_EMAIL = "admin@studymatch.pt";

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserService service;

    @BeforeEach
    void setUp() {
        service = new UserService(
                userRepository,
                studentRepository,
                passwordEncoder
        );
    }

    // ----- Create: success -----

    @Test
    void shouldCreateAdminAccountWithHashedPassword() {

        when(passwordEncoder.encode("password123")).thenReturn("HASH");
        when(userRepository.saveAndFlush(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDTO response = service.createUser(
                new UserCreateRequestDTO(
                        "Ana Admin", "ana@studymatch.pt",
                        "password123", "ADMIN", null)
        );

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
       verify(userRepository).saveAndFlush(captor.capture());
        User saved = captor.getValue();

        assertEquals("HASH", saved.getPasswordHash());
        assertEquals(Role.ADMIN, saved.getRole());
        assertTrue(saved.isActive());
        assertEquals("Ana Admin", response.getName());
        assertEquals("ADMIN", response.getRole());
        assertNull(response.getStudentId());
    }

    @Test
    void shouldCreateStudentAccountLinkedToExistingStudent() {

        Student student = new Student();
        student.setId(5L);

        when(studentRepository.findById(5L))
                .thenReturn(Optional.of(student));
        when(passwordEncoder.encode("password123")).thenReturn("HASH");
        when(userRepository.saveAndFlush(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDTO response = service.createUser(
                new UserCreateRequestDTO(
                        "Rui Student", "rui@studymatch.pt",
                        "password123", "STUDENT", 5L)
        );

        assertEquals("STUDENT", response.getRole());
        assertEquals(5L, response.getStudentId());
    }

    // ----- Create: rules -----

    @Test
    void shouldRejectDuplicateEmailWith409() {

        when(userRepository.existsByEmail("ana@studymatch.pt"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createUser(new UserCreateRequestDTO(
                        "Ana", "ana@studymatch.pt",
                        "password123", "ADMIN", null))
        );

        assertEquals(409, exception.getStatusCode().value());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
        void shouldReturn409WhenConcurrentRequestCreatesSameEmail() {

        String email = "ana@studymatch.pt";

        // the email does not exist when the initial check runs
        when(userRepository.existsByEmail(email))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("HASH");

        // another request creates the account before the insert completes
        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(new DataIntegrityViolationException(
                        "Duplicate email"
                ));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createUser(
                        new UserCreateRequestDTO(
                                "Ana",
                                email,
                                "password123",
                                "ADMIN",
                                null
                        )
                )
        );

        assertEquals(409, exception.getStatusCode().value());

        assertEquals(
                "A user with this email already exists",
                exception.getReason()
        );

        verify(userRepository).existsByEmail(email);
        verify(userRepository).saveAndFlush(any(User.class));
        }

    @Test
    void shouldRejectPasswordShorterThanEightCharacters() {

        // 7 characters
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createUser(new UserCreateRequestDTO(
                        "Ana", "ana@studymatch.pt",
                        "1234567", "ADMIN", null))
        );

        assertEquals(400, exception.getStatusCode().value());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldAcceptPasswordWithExactlyEightCharacters() {

        when(passwordEncoder.encode("12345678")).thenReturn("HASH");
       when(userRepository.saveAndFlush(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDTO response = service.createUser(
                new UserCreateRequestDTO(
                        "Ana", "ana@studymatch.pt",
                        "12345678", "TEACHER", null)
        );

        assertEquals("TEACHER", response.getRole());
    }

    @Test
    void shouldRejectInvalidRole() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createUser(new UserCreateRequestDTO(
                        "Ana", "ana@studymatch.pt",
                        "password123", "SUPERUSER", null))
        );

        assertEquals(400, exception.getStatusCode().value());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectStudentAccountWithoutStudentId() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createUser(new UserCreateRequestDTO(
                        "Rui", "rui@studymatch.pt",
                        "password123", "STUDENT", null))
        );

        assertEquals(400, exception.getStatusCode().value());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectStudentAccountForStudentThatDoesNotExist() {

        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createUser(new UserCreateRequestDTO(
                        "Rui", "rui@studymatch.pt",
                        "password123", "STUDENT", 99L))
        );

        assertEquals(404, exception.getStatusCode().value());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectSecondAccountForTheSameStudent() {

        when(studentRepository.findById(5L))
                .thenReturn(Optional.of(new Student()));
        when(userRepository.existsByStudentId(5L)).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createUser(new UserCreateRequestDTO(
                        "Rui", "rui@studymatch.pt",
                        "password123", "STUDENT", 5L))
        );

        assertEquals(409, exception.getStatusCode().value());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectStudentIdOnNonStudentAccount() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createUser(new UserCreateRequestDTO(
                        "Ana", "ana@studymatch.pt",
                        "password123", "TEACHER", 5L))
        );

        assertEquals(400, exception.getStatusCode().value());
        verify(userRepository, never()).save(any(User.class));
    }

    // ----- Responses never contain a password or a hash -----

    @Test
    void shouldNotExposePasswordOrHashWhenCreatingAUser() throws Exception {

        when(passwordEncoder.encode("password123")).thenReturn("SECRET-HASH");
        when(userRepository.saveAndFlush(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDTO response = service.createUser(
                new UserCreateRequestDTO(
                        "Ana", "ana@studymatch.pt",
                        "password123", "ADMIN", null)
        );

        assertContainsNoSecrets(response, "password123", "SECRET-HASH");
    }

    @Test
    void shouldNotExposePasswordOrHashWhenListingUsers() throws Exception {

        User user = existingUser(1L, ADMIN_EMAIL, Role.ADMIN);
        user.setPasswordHash("SECRET-HASH");

        when(userRepository.findAll()).thenReturn(List.of(user));

        List<UserResponseDTO> users = service.getAllUsers();

        assertEquals(1, users.size());
        assertContainsNoSecrets(users.get(0), "SECRET-HASH");
    }

    @Test
    void shouldNotExposePasswordOrHashWhenUpdatingAUser() throws Exception {

        User user = existingUser(2L, "teacher@studymatch.pt", Role.TEACHER);
        user.setPasswordHash("SECRET-HASH");

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDTO response = service.updateUser(
                2L,
                new UserUpdateRequestDTO("New Name", null, null),
                ADMIN_EMAIL
        );

        assertContainsNoSecrets(response, "SECRET-HASH");
    }

    // ----- Update: name, role and active -----

    @Test
    void shouldUpdateNameRoleAndActive() {

        User user = existingUser(2L, "teacher@studymatch.pt", Role.TEACHER);

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDTO response = service.updateUser(
                2L,
                new UserUpdateRequestDTO("New Name", "ADMIN", false),
                ADMIN_EMAIL
        );

        assertEquals("New Name", user.getName());
        assertEquals(Role.ADMIN, user.getRole());
        assertFalse(user.isActive());
        assertEquals("ADMIN", response.getRole());
        assertFalse(response.isActive());
    }

    @Test
    void shouldRejectUpdateOfUserThatDoesNotExist() {

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updateUser(
                        99L,
                        new UserUpdateRequestDTO("Name", null, null),
                        ADMIN_EMAIL)
        );

        assertEquals(404, exception.getStatusCode().value());
    }

    @Test
    void shouldRejectInvalidRoleOnUpdate() {

        User user = existingUser(2L, "teacher@studymatch.pt", Role.TEACHER);

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updateUser(
                        2L,
                        new UserUpdateRequestDTO(null, "BOSS", null),
                        ADMIN_EMAIL)
        );

        assertEquals(400, exception.getStatusCode().value());
        assertEquals(Role.TEACHER, user.getRole());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectStudentRoleWhenNoStudentIsLinked() {

        User user = existingUser(2L, "teacher@studymatch.pt", Role.TEACHER);

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updateUser(
                        2L,
                        new UserUpdateRequestDTO(null, "STUDENT", null),
                        ADMIN_EMAIL)
        );

        assertEquals(400, exception.getStatusCode().value());
        verify(userRepository, never()).save(any(User.class));
    }

    // ----- Update: an admin cannot deactivate their own account -----

    @Test
    void shouldRejectAdminDeactivatingTheirOwnAccount() {

        User admin = existingUser(1L, ADMIN_EMAIL, Role.ADMIN);

        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updateUser(
                        1L,
                        new UserUpdateRequestDTO(null, null, false),
                        ADMIN_EMAIL)
        );

        assertEquals(400, exception.getStatusCode().value());
        assertTrue(admin.isActive());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldAllowAdminToDeactivateAnotherAccount() {

        User teacher = existingUser(2L, "teacher@studymatch.pt", Role.TEACHER);

        when(userRepository.findById(2L)).thenReturn(Optional.of(teacher));
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.updateUser(
                2L,
                new UserUpdateRequestDTO(null, null, false),
                ADMIN_EMAIL
        );

        assertFalse(teacher.isActive());
    }

    @Test
    void shouldAllowAdminToKeepTheirOwnAccountActive() {

        User admin = existingUser(1L, ADMIN_EMAIL, Role.ADMIN);

        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.updateUser(
                1L,
                new UserUpdateRequestDTO("Admin Name", null, true),
                ADMIN_EMAIL
        );

        assertTrue(admin.isActive());
        assertEquals("Admin Name", admin.getName());
    }

    // ----- Change password -----

    @Test
    void shouldChangePasswordAndStoreOnlyTheHash() {

        User user = existingUser(2L, "teacher@studymatch.pt", Role.TEACHER);

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newpassword1")).thenReturn("NEW-HASH");

        service.changePassword(2L, new PasswordChangeRequestDTO("newpassword1"));

        assertEquals("NEW-HASH", user.getPasswordHash());
        verify(userRepository).save(user);
    }

    @Test
    void shouldRejectPasswordShorterThanEightCharactersOnPasswordChange() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.changePassword(
                        2L, new PasswordChangeRequestDTO("short"))
        );

        assertEquals(400, exception.getStatusCode().value());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectPasswordChangeForUserThatDoesNotExist() {

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.changePassword(
                        99L, new PasswordChangeRequestDTO("newpassword1"))
        );

        assertEquals(404, exception.getStatusCode().value());
    }

    // ----- Input limits (#162) and email format (#163) -----

    private int createStatus(String name, String email, String password) {
        return assertThrows(
                ResponseStatusException.class,
                () -> service.createUser(new UserCreateRequestDTO(
                        name, email, password, "TEACHER", null))
        ).getStatusCode().value();
    }

    @Test
    void shouldRejectPasswordLongerThan72BytesWith400() {
        assertEquals(400, createStatus("Ana", "ana@studymatch.pt", "a".repeat(73)));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldAcceptPasswordWithExactly72Bytes() {
        when(passwordEncoder.encode("a".repeat(72))).thenReturn("HASH");
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDTO response = service.createUser(new UserCreateRequestDTO(
                "Ana", "ana@studymatch.pt", "a".repeat(72), "TEACHER", null));

        assertNotNull(response);
    }

    @Test
    void shouldCountPasswordLimitInBytesNotCharacters() {
        // 37 characters of 2 bytes each = 74 bytes
        assertEquals(400, createStatus("Ana", "ana@studymatch.pt", "ç".repeat(37)));
    }

    @Test
    void shouldRejectNameLongerThan255CharactersWith400() {
        assertEquals(400, createStatus("a".repeat(256), "ana@studymatch.pt", "password123"));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectEmailLongerThan255CharactersWith400() {
        String email = "a".repeat(250) + "@studymatch.pt";
        assertEquals(400, createStatus("Ana", email, "password123"));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectEmailWithoutValidFormatWith400() {
        for (String email : List.of("users", "/etc/passwd", "ana@studymatch", "ana studymatch.pt", "@studymatch.pt")) {
            assertEquals(400, createStatus("Ana", email, "password123"), email);
        }
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectNameLongerThan255CharactersOnUpdate() {
        User user = existingUser(5L, "ana@studymatch.pt", Role.TEACHER);
        when(userRepository.findById(5L)).thenReturn(Optional.of(user));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updateUser(5L,
                        new UserUpdateRequestDTO("a".repeat(256), null, null),
                        ADMIN_EMAIL)
        );

        assertEquals(400, exception.getStatusCode().value());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectPasswordLongerThan72BytesOnPasswordChange() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.changePassword(5L, new PasswordChangeRequestDTO("a".repeat(73)))
        );

        assertEquals(400, exception.getStatusCode().value());
        verify(userRepository, never()).save(any(User.class));
    }

    // ----- Helpers -----

    private User existingUser(Long id, String email, Role role) {

        User user = new User(email, "old-hash", role);
        user.setId(id);
        user.setName("Old Name");

        return user;
    }

    // The response must have no password/hash field and no value that
    // contains one of the given secrets.
    private void assertContainsNoSecrets(
            UserResponseDTO response, String... secrets) throws Exception {

        assertNotNull(response);

        for (Field field : UserResponseDTO.class.getDeclaredFields()) {

            String fieldName = field.getName().toLowerCase();

            assertFalse(fieldName.contains("password"),
                    "Response has a password field: " + field.getName());
            assertFalse(fieldName.contains("hash"),
                    "Response has a hash field: " + field.getName());

            field.setAccessible(true);
            Object value = field.get(response);

            if (value != null) {
                for (String secret : secrets) {
                    assertFalse(value.toString().contains(secret),
                            "Field " + field.getName() + " contains a secret");
                }
            }
        }
    }
}