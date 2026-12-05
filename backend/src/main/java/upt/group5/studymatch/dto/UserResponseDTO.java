package upt.group5.studymatch.dto;

import upt.group5.studymatch.model.User;

// Response sent to the client. It must never contain a password or a hash.
public class UserResponseDTO {

    private Long id;
    private String name;
    private String email;
    private String role;
    private boolean active;
    private Long studentId;

    public UserResponseDTO() {
    }

    public UserResponseDTO(Long id, String name, String email, String role,
                           boolean active, Long studentId) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.active = active;
        this.studentId = studentId;
    }

    public static UserResponseDTO from(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                user.isActive(),
                user.getStudent() != null ? user.getStudent().getId() : null
        );
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public Long getStudentId() {
        return studentId;
    }
}