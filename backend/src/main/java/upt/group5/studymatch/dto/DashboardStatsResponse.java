package upt.group5.studymatch.dto;

// summary statistics shown on the dashboard
public class DashboardStatsResponse {

    // all registered students
    private final long totalStudents;

    // students with at least one academic record
    private final long studentsWithAcademicRecords;

    // students who completed the self-assessment for every skill
    private final long studentsWithCompletedSelfAssessment;

    // students who can take part in group formation
    private final long eligibleStudents;

    // students who cannot be grouped because information is missing
    private final long studentsWithMissingInformation;

    private final long totalFormations;
    private final long totalStudyGroups;

    public DashboardStatsResponse(
            long totalStudents,
            long studentsWithAcademicRecords,
            long studentsWithCompletedSelfAssessment,
            long eligibleStudents,
            long studentsWithMissingInformation,
            long totalFormations,
            long totalStudyGroups) {

        this.totalStudents = totalStudents;
        this.studentsWithAcademicRecords = studentsWithAcademicRecords;
        this.studentsWithCompletedSelfAssessment =
                studentsWithCompletedSelfAssessment;
        this.eligibleStudents = eligibleStudents;
        this.studentsWithMissingInformation = studentsWithMissingInformation;
        this.totalFormations = totalFormations;
        this.totalStudyGroups = totalStudyGroups;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public long getStudentsWithAcademicRecords() {
        return studentsWithAcademicRecords;
    }

    public long getStudentsWithCompletedSelfAssessment() {
        return studentsWithCompletedSelfAssessment;
    }

    public long getEligibleStudents() {
        return eligibleStudents;
    }

    public long getStudentsWithMissingInformation() {
        return studentsWithMissingInformation;
    }

    public long getTotalFormations() {
        return totalFormations;
    }

    public long getTotalStudyGroups() {
        return totalStudyGroups;
    }
}