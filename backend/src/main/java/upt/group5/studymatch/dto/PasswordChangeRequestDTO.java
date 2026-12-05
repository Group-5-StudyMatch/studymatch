package upt.group5.studymatch.dto;

public class PasswordChangeRequestDTO {

    private String password;

    public PasswordChangeRequestDTO() {
    }

    public PasswordChangeRequestDTO(String password) {
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}