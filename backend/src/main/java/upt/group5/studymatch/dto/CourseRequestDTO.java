package upt.group5.studymatch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CourseRequestDTO(@NotBlank @Size(max = 255) String name) {}
