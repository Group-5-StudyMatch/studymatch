package upt.group5.studymatch.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import upt.group5.studymatch.dto.DashboardStatsResponse;
import upt.group5.studymatch.model.AcademicRecord;
import upt.group5.studymatch.model.Course;
import upt.group5.studymatch.model.CourseUnit;
import upt.group5.studymatch.model.Formation;
import upt.group5.studymatch.model.FormationStrategy;
import upt.group5.studymatch.model.SelfAssessment;
import upt.group5.studymatch.model.Skill;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.model.StudyGroup;
import upt.group5.studymatch.repository.AcademicRecordRepository;
import upt.group5.studymatch.repository.CourseRepository;
import upt.group5.studymatch.repository.CourseUnitRepository;
import upt.group5.studymatch.repository.FormationRepository;
import upt.group5.studymatch.repository.SelfAssessmentRepository;
import upt.group5.studymatch.repository.SkillRepository;
import upt.group5.studymatch.repository.StudentRepository;
import upt.group5.studymatch.repository.StudyGroupRepository;

// runs the real queries against an in-memory database
@DataJpaTest
@Import(StatsService.class)
class StatsServiceTest {

    @Autowired
    private StatsService statsService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private AcademicRecordRepository academicRecordRepository;

    @Autowired
    private SelfAssessmentRepository selfAssessmentRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CourseUnitRepository courseUnitRepository;

    @Autowired
    private FormationRepository formationRepository;

    @Autowired
    private StudyGroupRepository studyGroupRepository;

    private final List<Skill> skills = new ArrayList<>();
    private CourseUnit courseUnit;
    private int studentCounter = 0;

    @BeforeEach
    void setUp() {

        // the eight skills of the competency profile
        for (int i = 1; i <= StudentEligibilityService.REQUIRED_COMPETENCIES; i++) {
            skills.add(skillRepository.save(new Skill("Stats Skill " + i)));
        }

        Course course = courseRepository.save(new Course("Stats Course"));
        courseUnit = courseUnitRepository.save(
                new CourseUnit("Stats Course Unit", course)
        );
    }

    // helpers

    private Student saveStudent() {
        studentCounter++;
        return studentRepository.save(new Student(
                "2026" + studentCounter,
                "Student " + studentCounter,
                "stats" + studentCounter + "@example.com"
        ));
    }

    private void addAcademicRecords(Student student, int count) {
        for (int i = 1; i <= count; i++) {
            academicRecordRepository.save(
                    new AcademicRecord(student, courseUnit, "Test " + i, 14)
            );
        }
    }

    // answers the first "count" skills of the questionnaire
    private void addSelfAssessments(Student student, int count) {
        for (int i = 0; i < count; i++) {
            selfAssessmentRepository.save(
                    new SelfAssessment(student, skills.get(i), 2)
            );
        }
    }

    // empty database

    @Test
    void shouldReturnZeroForEveryStatisticWhenDatabaseIsEmpty() {

        DashboardStatsResponse stats = statsService.getStats();

        assertEquals(0, stats.getTotalStudents());
        assertEquals(0, stats.getStudentsWithAcademicRecords());
        assertEquals(0, stats.getStudentsWithCompletedSelfAssessment());
        assertEquals(0, stats.getEligibleStudents());
        assertEquals(0, stats.getStudentsWithMissingInformation());
        assertEquals(0, stats.getTotalFormations());
        assertEquals(0, stats.getTotalStudyGroups());
    }

    @Test
    void shouldCountStudentsWithoutAnyDataAsMissingInformation() {

        saveStudent();
        saveStudent();

        DashboardStatsResponse stats = statsService.getStats();

        assertEquals(2, stats.getTotalStudents());
        assertEquals(0, stats.getEligibleStudents());
        assertEquals(2, stats.getStudentsWithMissingInformation());
    }

    // populated database

    @Test
    void shouldCountEachStatisticOnPopulatedDatabase() {

        // academic records only
        Student academic = saveStudent();
        addAcademicRecords(academic, 2);

        // complete self-assessment only
        Student selfAssessed = saveStudent();
        addSelfAssessments(selfAssessed, 8);

        // both sources: must be counted once as eligible
        Student both = saveStudent();
        addAcademicRecords(both, 1);
        addSelfAssessments(both, 8);

        // incomplete self-assessment: missing information
        Student partial = saveStudent();
        addSelfAssessments(partial, 7);

        // no data at all: missing information
        saveStudent();

        Formation formation = formationRepository.save(
                new Formation("Stats Formation", FormationStrategy.COMPLEMENTARY, null)
        );
        studyGroupRepository.save(new StudyGroup(formation, 1, new BigDecimal("0.8000")));
        studyGroupRepository.save(new StudyGroup(formation, 2, new BigDecimal("0.7000")));

        DashboardStatsResponse stats = statsService.getStats();

        assertEquals(5, stats.getTotalStudents());
        assertEquals(2, stats.getStudentsWithAcademicRecords());
        assertEquals(2, stats.getStudentsWithCompletedSelfAssessment());
        assertEquals(3, stats.getEligibleStudents());
        assertEquals(2, stats.getStudentsWithMissingInformation());
        assertEquals(1, stats.getTotalFormations());
        assertEquals(2, stats.getTotalStudyGroups());
    }

    @Test
    void shouldCountAStudentOnlyOnceWhenTheyHaveManyAcademicRecords() {

        Student student = saveStudent();
        addAcademicRecords(student, 4);

        DashboardStatsResponse stats = statsService.getStats();

        assertEquals(1, stats.getTotalStudents());
        assertEquals(1, stats.getStudentsWithAcademicRecords());
        assertEquals(1, stats.getEligibleStudents());
        assertEquals(0, stats.getStudentsWithMissingInformation());
    }

    @Test
    void shouldNotCountAnIncompleteSelfAssessment() {

        Student student = saveStudent();
        addSelfAssessments(student, 7);

        DashboardStatsResponse stats = statsService.getStats();

        assertEquals(0, stats.getStudentsWithCompletedSelfAssessment());
        assertEquals(0, stats.getEligibleStudents());
        assertEquals(1, stats.getStudentsWithMissingInformation());
    }

    @Test
    void shouldCountFormationsThatHaveNoGroupsYet() {

        formationRepository.save(
                new Formation("Empty Formation", FormationStrategy.COMPLEMENTARY, null)
        );

        DashboardStatsResponse stats = statsService.getStats();

        assertEquals(1, stats.getTotalFormations());
        assertEquals(0, stats.getTotalStudyGroups());
    }

    @Test
    void shouldReflectChangesMadeAfterThePreviousCall() {

        assertEquals(0, statsService.getStats().getTotalStudents());

        Student student = saveStudent();
        addAcademicRecords(student, 1);

        DashboardStatsResponse stats = statsService.getStats();

        assertEquals(1, stats.getTotalStudents());
        assertEquals(1, stats.getEligibleStudents());
    }
}