package upt.group5.studymatch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class StudentPersonalUpdateDTO {

    @NotBlank
    @Size(max = 255)
    private String name;

    public StudentPersonalUpdateDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
