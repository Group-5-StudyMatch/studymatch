package upt.group5.studymatch.repository;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import upt.group5.studymatch.model.Formation;
import upt.group5.studymatch.model.FormationStrategy;
import upt.group5.studymatch.model.GroupMember;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.model.StudyGroup;

@DataJpaTest
class FormationRepositoryTest {

    @Autowired
    private FormationRepository formationRepository;

    @Autowired
    private StudyGroupRepository studyGroupRepository;

    @Autowired
    private GroupMemberRepository groupMemberRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void shouldSaveFormationWithTwoGroups() {

        // creates and saves a formation
        Formation formation = new Formation(
                "Test Formation",
                FormationStrategy.COMPLEMENTARY,
                null
        );

        formation = formationRepository.saveAndFlush(formation);

        // creates two groups belonging to the same formation
        StudyGroup group1 = new StudyGroup(
                formation, 1, new BigDecimal("0.8500")
        );

        StudyGroup group2 = new StudyGroup(
                formation, 2, new BigDecimal("0.7500")
        );

        group1 = studyGroupRepository.saveAndFlush(group1);
        group2 = studyGroupRepository.saveAndFlush(group2);

        // retrieves the saved entities
        Formation savedFormation = formationRepository
                .findById(formation.getId()).orElseThrow();

        StudyGroup savedGroup1 = studyGroupRepository
                .findById(group1.getId()).orElseThrow();

        StudyGroup savedGroup2 = studyGroupRepository
                .findById(group2.getId()).orElseThrow();

        // verifies the formation information
        assertNotNull(savedFormation.getId());
        assertNotNull(savedFormation.getCreatedAt());
        assertEquals("Test Formation", savedFormation.getName());
        assertEquals(
                FormationStrategy.COMPLEMENTARY,
                savedFormation.getStrategy()
        );

        // verifies that both groups belong to the same formation
        assertEquals(
                savedFormation.getId(),
                savedGroup1.getFormation().getId()
        );

        assertEquals(
                savedFormation.getId(),
                savedGroup2.getFormation().getId()
        );

        // verifies group numbers and scores
        assertEquals(1, savedGroup1.getNumber());
        assertEquals(2, savedGroup2.getNumber());

        assertEquals(
                0,
                new BigDecimal("0.8500")
                        .compareTo(savedGroup1.getScore())
        );

        assertEquals(
                0,
                new BigDecimal("0.7500")
                        .compareTo(savedGroup2.getScore())
        );
    }

    @Test
    void shouldRejectStudentInTwoGroupsOfSameFormation() {

        // creates a formation with two groups
        Formation formation = formationRepository.saveAndFlush(
                new Formation(
                        "Duplicate Member Test",
                        FormationStrategy.SIMILAR,
                        null
                )
        );

        StudyGroup group1 = studyGroupRepository.saveAndFlush(
                new StudyGroup(
                        formation, 1, new BigDecimal("0.8000")
                )
        );

        StudyGroup group2 = studyGroupRepository.saveAndFlush(
                new StudyGroup(
                        formation, 2, new BigDecimal("0.9000")
                )
        );

        // creates a student for the test
        Student student = studentRepository.saveAndFlush(
                new Student(
                        "990055",
                        "G1 Test Student",
                        "g1test@example.com"
                )
        );

        // assigns the student to the first group
        GroupMember firstMember = new GroupMember(group1, student);

        firstMember = groupMemberRepository.saveAndFlush(firstMember);

        assertNotNull(firstMember.getId());

        // attempts to assign the same student to the second group
        GroupMember duplicateMember = new GroupMember(group2, student);

        // verifies that the database rejects the duplicate membership
        assertThrows(
                DataIntegrityViolationException.class,
                () -> groupMemberRepository.saveAndFlush(duplicateMember)
        );
    }

        @Test
    void shouldRejectDuplicateStudentInSameGroup() {

        // creates a formation and a group
        Formation formation = formationRepository.saveAndFlush(
                new Formation(
                        "Same Group Test",
                        FormationStrategy.COMPLEMENTARY,
                        null
                )
        );

        StudyGroup group = studyGroupRepository.saveAndFlush(
                new StudyGroup(
                        formation, 1, new BigDecimal("0.8000")
                )
        );

        // creates a student for the test
        Student student = studentRepository.saveAndFlush(
                new Student(
                        "990056",
                        "Duplicate Student",
                        "g1duplicate@example.com"
                )
        );

        // assigns the student to the group
        groupMemberRepository.saveAndFlush(
                new GroupMember(group, student)
        );

        // verifies that duplicate membership is rejected
        assertThrows(
                DataIntegrityViolationException.class,
                () -> groupMemberRepository.saveAndFlush(
                        new GroupMember(group, student)
                )
        );
    }

    @Test
    void shouldAllowStudentInDifferentFormations() {

        // creates two different formations
        Formation formation1 = formationRepository.saveAndFlush(
                new Formation(
                        "First Formation",
                        FormationStrategy.COMPLEMENTARY,
                        null
                )
        );

        Formation formation2 = formationRepository.saveAndFlush(
                new Formation(
                        "Second Formation",
                        FormationStrategy.SIMILAR,
                        null
                )
        );

        // creates one group for each formation
        StudyGroup group1 = studyGroupRepository.saveAndFlush(
                new StudyGroup(
                        formation1, 1, new BigDecimal("0.8000")
                )
        );

        StudyGroup group2 = studyGroupRepository.saveAndFlush(
                new StudyGroup(
                        formation2, 1, new BigDecimal("0.9000")
                )
        );

        // creates a student for the test
        Student student = studentRepository.saveAndFlush(
                new Student(
                        "990057",
                        "Multiple Formations Student",
                        "g1multiple@example.com"
                )
        );

        // assigns the same student to different formations
        GroupMember member1 = groupMemberRepository.saveAndFlush(
                new GroupMember(group1, student)
        );

        GroupMember member2 = groupMemberRepository.saveAndFlush(
                new GroupMember(group2, student)
        );

        // verifies that both memberships were saved
        assertNotNull(member1.getId());
        assertNotNull(member2.getId());

        assertNotEquals(member1.getId(), member2.getId());

        assertEquals(
                member1.getStudent().getId(),
                member2.getStudent().getId()
        );

        assertNotEquals(
                member1.getFormation().getId(),
                member2.getFormation().getId()
        );
    }
}