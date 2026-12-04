package upt.group5.studymatch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;

public class StudentRequestDTO {

    @NotBlank
    @Size(max = 255)
    private String institutionalNumber;
    @NotBlank
    @Size(max = 255)
    private String name;
    @NotBlank
    @Email
    @Size(max = 255)
    private String email;

    public StudentRequestDTO() {
    }

    public String getInstitutionalNumber() {
        return institutionalNumber;
    }

    public void setInstitutionalNumber(String institutionalNumber) {
        this.institutionalNumber = institutionalNumber;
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
}
