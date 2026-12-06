package upt.group5.studymatch.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// request to swap two students that belong to different groups of the same formation
public record SwapStudentsRequest(

        @NotNull(message = "First student ID is required")
        @Positive(message = "First student ID must be positive")
        Long firstStudentId,

        @NotNull(message = "Second student ID is required")
        @Positive(message = "Second student ID must be positive")
        Long secondStudentId) {
}