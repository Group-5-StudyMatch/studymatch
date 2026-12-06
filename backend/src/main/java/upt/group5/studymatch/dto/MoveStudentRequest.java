package upt.group5.studymatch.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// request to move one student from a group to another group of the same formation
public record MoveStudentRequest(

        @NotNull(message = "Student ID is required")
        @Positive(message = "Student ID must be positive")
        Long studentId,

        @NotNull(message = "Source group ID is required")
        @Positive(message = "Source group ID must be positive")
        Long fromGroupId,

        @NotNull(message = "Target group ID is required")
        @Positive(message = "Target group ID must be positive")
        Long toGroupId) {
}