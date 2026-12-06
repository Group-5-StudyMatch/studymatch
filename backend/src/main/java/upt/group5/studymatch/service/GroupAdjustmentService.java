package upt.group5.studymatch.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import upt.group5.studymatch.dto.AdjustedGroupResponse;
import upt.group5.studymatch.dto.GroupAdjustmentResponse;
import upt.group5.studymatch.dto.GroupExplanation;
import upt.group5.studymatch.dto.MoveStudentRequest;
import upt.group5.studymatch.dto.SwapStudentsRequest;
import upt.group5.studymatch.model.Formation;
import upt.group5.studymatch.model.FormationStrategy;
import upt.group5.studymatch.model.GroupMember;
import upt.group5.studymatch.model.StudentCompetencyVector;
import upt.group5.studymatch.model.StudyGroup;
import upt.group5.studymatch.repository.FormationRepository;
import upt.group5.studymatch.repository.GroupMemberRepository;
import upt.group5.studymatch.repository.StudentRepository;
import upt.group5.studymatch.repository.StudyGroupRepository;

// manual adjustments of generated groups (move and swap)
@Service
public class GroupAdjustmentService {

    static final int MIN_GROUP_SIZE = 4;
    static final int MAX_GROUP_SIZE = 5;

    private final FormationRepository formationRepository;
    private final StudyGroupRepository studyGroupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final StudentRepository studentRepository;
    private final StudentCompetencyVectorService vectorService;

    public GroupAdjustmentService(
            FormationRepository formationRepository,
            StudyGroupRepository studyGroupRepository,
            GroupMemberRepository groupMemberRepository,
            StudentRepository studentRepository,
            StudentCompetencyVectorService vectorService) {

        this.formationRepository = formationRepository;
        this.studyGroupRepository = studyGroupRepository;
        this.groupMemberRepository = groupMemberRepository;
        this.studentRepository = studentRepository;
        this.vectorService = vectorService;
    }

    // moves a student to another group of the same formation
    @Transactional
    public GroupAdjustmentResponse moveStudent(
            Long formationId,
            MoveStudentRequest request) {

        Formation formation = lockFormation(formationId);

        StudyGroup from = findGroup(formation, request.fromGroupId());
        StudyGroup to = findGroup(formation, request.toGroupId());

        if (from.getId().equals(to.getId())) {
            throw badRequest("The source and target groups must be different");
        }

        requireStudent(request.studentId());

        List<GroupMember> members = groupMemberRepository
                .findByFormationIdOrderByStudentIdAsc(formationId);

        GroupMember moving = findMember(members, request.studentId());

        if (moving == null || !moving.getGroup().getId().equals(from.getId())) {
            throw badRequest("Student " + request.studentId()
                    + " is not a member of group " + from.getId());
        }

        // all checks are done before anything is changed
        if (countMembers(members, from) - 1 < MIN_GROUP_SIZE) {
            throw conflict("Group " + from.getId()
                    + " must keep at least " + MIN_GROUP_SIZE + " students");
        }

        if (countMembers(members, to) + 1 > MAX_GROUP_SIZE) {
            throw conflict("Group " + to.getId()
                    + " cannot have more than " + MAX_GROUP_SIZE + " students");
        }

        moving.setGroup(to);
        groupMemberRepository.save(moving);

        return recalculate(formation, members, List.of(from, to));
    }

    // swaps two students that belong to different groups of the same formation
    @Transactional
    public GroupAdjustmentResponse swapStudents(
            Long formationId,
            SwapStudentsRequest request) {

        Formation formation = lockFormation(formationId);

        Long firstId = request.firstStudentId();
        Long secondId = request.secondStudentId();

        if (firstId.equals(secondId)) {
            throw badRequest("Two different students are required");
        }

        requireStudent(firstId);
        requireStudent(secondId);

        List<GroupMember> members = groupMemberRepository
                .findByFormationIdOrderByStudentIdAsc(formationId);

        GroupMember first = findMember(members, firstId);
        GroupMember second = findMember(members, secondId);

        if (first == null) {
            throw badRequest("Student " + firstId
                    + " is not assigned to a group of this formation");
        }

        if (second == null) {
            throw badRequest("Student " + secondId
                    + " is not assigned to a group of this formation");
        }

        StudyGroup firstGroup = first.getGroup();
        StudyGroup secondGroup = second.getGroup();

        if (firstGroup.getId().equals(secondGroup.getId())) {
            throw badRequest("The students must belong to different groups");
        }

        // the group sizes do not change when two students are swapped
        first.setGroup(secondGroup);
        second.setGroup(firstGroup);
        groupMemberRepository.saveAll(List.of(first, second));

        return recalculate(formation, members, List.of(firstGroup, secondGroup));
    }

    // locks the formation so that adjustments do not run at the same time
    private Formation lockFormation(Long formationId) {

        if (formationId == null || formationId <= 0) {
            throw badRequest("Invalid formation ID");
        }

        Formation formation = formationRepository
                .findByIdForUpdate(formationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Formation not found: " + formationId));
        if (formation.getCompletedAt() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Project is completed");
        }
        return formation;
    }

    // finds a group and checks that it belongs to the formation
    private StudyGroup findGroup(Formation formation, Long groupId) {

        StudyGroup group = studyGroupRepository
                .findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Group not found: " + groupId));

        if (!group.getFormation().getId().equals(formation.getId())) {
            throw badRequest("Group " + groupId
                    + " does not belong to formation " + formation.getId());
        }

        return group;
    }

    private void requireStudent(Long studentId) {

        if (!studentRepository.existsById(studentId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Student not found: " + studentId);
        }
    }

    private GroupMember findMember(List<GroupMember> members, Long studentId) {

        for (GroupMember member : members) {
            if (member.getStudent().getId().equals(studentId)) {
                return member;
            }
        }

        return null;
    }

    private int countMembers(List<GroupMember> members, StudyGroup group) {

        int count = 0;

        for (GroupMember member : members) {
            if (member.getGroup().getId().equals(group.getId())) {
                count++;
            }
        }

        return count;
    }

    // recalculates the score and the explanation of the changed groups
    private GroupAdjustmentResponse recalculate(
            Formation formation,
            List<GroupMember> members,
            List<StudyGroup> changedGroups) {

        FormationStrategy strategy = formation.getStrategy();

        // the changed groups ordered by group number
        Map<Long, StudyGroup> groupsById = new LinkedHashMap<>();
        changedGroups.stream()
                .sorted(Comparator.comparing(StudyGroup::getNumber))
                .forEach(group -> groupsById.put(group.getId(), group));

        List<AdjustedGroupResponse> responses = new ArrayList<>();

        for (StudyGroup group : groupsById.values()) {

            List<Long> studentIds = members.stream()
                    .filter(member -> member.getGroup().getId().equals(group.getId()))
                    .map(member -> member.getStudent().getId())
                    .sorted()
                    .toList();

            List<StudentCompetencyVector> vectors = studentIds.stream()
                    .map(vectorService::buildVector)
                    .toList();
            if (!MatchingService.compatibleCatalogues(vectors)) {
                throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,
                        "Cannot adjust groups with incompatible competency catalogues");
            }

            double score = switch (strategy) {
                case COMPLEMENTARY ->
                        GroupScoreCalculator.calculateComplementaryScore(vectors);
                case SIMILAR ->
                        GroupScoreCalculator.calculateSimilarScore(vectors);
            };

            GroupExplanation explanation =
                    GroupExplanationCalculator.explain(vectors, strategy);

            group.setScore(
                    BigDecimal.valueOf(score).setScale(4, RoundingMode.HALF_UP));
            studyGroupRepository.save(group);

            responses.add(new AdjustedGroupResponse(
                    group.getId(),
                    group.getNumber(),
                    group.getScore(),
                    studentIds,
                    explanation));
        }

        return new GroupAdjustmentResponse(formation.getId(), responses);
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}