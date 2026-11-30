package upt.group5.studymatch.exception;

// thrown when students cannot be distributed into groups of 4 or 5
public class InvalidGroupConfigurationException extends RuntimeException {

    public InvalidGroupConfigurationException(int numberOfStudents) {
        super("Cannot build groups of 4 or 5 for "
                + numberOfStudents + " students");
    }
}