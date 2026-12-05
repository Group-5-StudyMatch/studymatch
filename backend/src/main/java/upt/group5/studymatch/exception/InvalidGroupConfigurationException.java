package upt.group5.studymatch.exception;

import java.util.List;

// thrown when students cannot be distributed into groups of 4 or 5
public class InvalidGroupConfigurationException extends RuntimeException {

    private final int numberOfStudents;
    private final List<Long> excludedStudentIds;

    public InvalidGroupConfigurationException(int numberOfStudents) {
        this(numberOfStudents, List.of());
    }

    public InvalidGroupConfigurationException(
            int numberOfStudents,
            List<Long> excludedStudentIds) {

        super("Cannot build groups of 4 or 5 for "
                + numberOfStudents + " students");

        this.numberOfStudents = numberOfStudents;
        this.excludedStudentIds = List.copyOf(excludedStudentIds);
    }

    public int getNumberOfStudents() {
        return numberOfStudents;
    }

    public List<Long> getExcludedStudentIds() {
        return excludedStudentIds;
    }
}