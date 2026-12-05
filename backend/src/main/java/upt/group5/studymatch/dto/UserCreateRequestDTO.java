package upt.group5.studymatch.dto;

public class UserCreateRequestDTO {

    private String name;
    private String email;
    private String password;
    private String role;
    private Long studentId;

    public UserCreateRequestDTO() {
    }

    public UserCreateRequestDTO(String name, String email, String password,
                                String role, Long studentId) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }
}