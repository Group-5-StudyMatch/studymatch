package upt.group5.studymatch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CourseUnitRequestDTO(
        @NotBlank @Size(max = 255) String name,
        @NotNull @Positive Long courseId) {}
