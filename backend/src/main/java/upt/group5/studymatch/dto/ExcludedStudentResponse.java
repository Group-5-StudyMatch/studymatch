package upt.group5.studymatch.dto;

public class ExcludedStudentResponse {

    // identifies the excluded student
    private final Long studentId;

    // stores the name of the excluded student
    private final String studentName;

    // explains why the student was excluded
    private final String reason;

    public ExcludedStudentResponse(
            Long studentId,
            String studentName,
            String reason) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.reason = reason;
    }

    public Long getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getReason() {
        return reason;
    }
}
