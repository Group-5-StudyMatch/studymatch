package upt.group5.studymatch.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import upt.group5.studymatch.dto.CreateFormationRequest;
import upt.group5.studymatch.dto.ExcludedStudentResponse;
import upt.group5.studymatch.dto.FormationResponse;
import upt.group5.studymatch.dto.FormationSummaryResponse;
import upt.group5.studymatch.dto.MatchingGroupResult;
import upt.group5.studymatch.dto.MatchingResult;
import upt.group5.studymatch.dto.StudyGroupResponse;
import upt.group5.studymatch.model.Formation;
import upt.group5.studymatch.model.FormationStudent;
import upt.group5.studymatch.model.GroupMember;
import upt.group5.studymatch.model.Student;
import upt.group5.studymatch.model.StudyGroup;
import upt.group5.studymatch.model.User;
import upt.group5.studymatch.repository.FormationRepository;
import upt.group5.studymatch.repository.FormationStudentRepository;
import upt.group5.studymatch.repository.GroupMemberRepository;
import upt.group5.studymatch.repository.StudentRepository;
import upt.group5.studymatch.repository.StudyGroupRepository;
import upt.group5.studymatch.repository.UserRepository;

@Service
public class FormationService {

    private static final String EXCLUSION_REASON =
            "No academic records or completed onboarding";

    private final FormationRepository formationRepository;
    private final FormationStudentRepository formationStudentRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final StudyGroupRepository studyGroupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final MatchingService matchingService;

    @org.springframework.beans.factory.annotation.Autowired
    private upt.group5.studymatch.repository.CourseUnitRepository activityUnits;

    public FormationService(
            FormationRepository formationRepository,
            FormationStudentRepository formationStudentRepository,
            StudentRepository studentRepository,
            UserRepository userRepository,
            StudyGroupRepository studyGroupRepository,
            GroupMemberRepository groupMemberRepository,
            MatchingService matchingService) {

        this.formationRepository = formationRepository;
        this.formationStudentRepository = formationStudentRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.studyGroupRepository = studyGroupRepository;
        this.groupMemberRepository = groupMemberRepository;
        this.matchingService = matchingService;
    }

    // creates a formation and stores the selected students
    @Transactional
    public FormationResponse createFormation(
            CreateFormationRequest request,
            String creatorEmail) {

        validateCreateRequest(request);

        User creator = findCreator(creatorEmail);

        // retrieves the selected students before saving the formation
        List<Student> students = new ArrayList<>();

        List<Long> sortedStudentIds = request.getStudentIds()
                .stream()
                .sorted()
                .toList();

        for (Long studentId : sortedStudentIds) {

            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Student not found: " + studentId
                    ));

            students.add(student);
        }

        // creates and saves the formation
        Formation formation = new Formation(
                request.getName().strip(),
                request.getStrategy(),
                creator.getId()
        );

        if (request.getCourseUnitId() != null) {
            var unit = activityUnits.findById(request.getCourseUnitId()).orElseThrow(() ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "Course unit not found"));
            ActivityRules.requireUnitAccess(creator, unit);
            ActivityRules.requireCohort(students, unit);
            formation.setCourseUnit(unit);
        }

        formation = formationRepository.save(formation);

        // associates the selected students with the formation
        List<FormationStudent> selectedStudents = new ArrayList<>();

        for (Student student : students) {

            selectedStudents.add(
                    new FormationStudent(formation, student)
            );
        }

        formationStudentRepository.saveAll(selectedStudents);

        // returns the formation before group generation
        return new FormationResponse(
                formation.getId(),
                formation.getName(),
                formation.getStrategy(),
                formation.getCreatedAt(),
                formation.getCreatedBy(),
                sortedStudentIds,
                List.of(),
                List.of()
        ).withActivity(formation);
    }

    // generates and persists the groups of an existing formation
    @Transactional
    public FormationResponse generateFormation(Long formationId) {

        if (formationId == null || formationId <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid formation ID"
            );
        }

        // locks the formation during group generation
        Formation formation = formationRepository
                .findByIdForUpdate(formationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Formation not found: " + formationId
                ));

        if (formation.getCompletedAt() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Project is completed");
        }

        // prevents groups from being generated more than once
        if (studyGroupRepository.existsByFormationId(formationId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Groups have already been generated for this formation"
            );
        }

        // retrieves the students originally selected for the formation
        List<FormationStudent> selectedStudents =
                formationStudentRepository
                        .findByFormationIdOrderByStudentIdAsc(formationId);

        if (selectedStudents.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The formation has no selected students"
            );
        }

        List<Long> studentIds = selectedStudents.stream()
                .map(selection -> selection.getStudent().getId())
                .toList();

        if (formation.getCourseUnit() != null) {
            ActivityRules.requireCohort(selectedStudents.stream().map(FormationStudent::getStudent).toList(),
                    formation.getCourseUnit());
        }

        // executes the matching service using the stored strategy
        MatchingResult matchingResult = matchingService.generateFormation(
                studentIds,
                formation.getStrategy()
        );

        // creates a map for efficient student lookup
        Map<Long, Student> studentsById = new HashMap<>();

        for (FormationStudent selection : selectedStudents) {

            Student student = selection.getStudent();

            studentsById.put(student.getId(), student);
        }

        // identifies the students excluded by the matching service
        Set<Long> excludedIds = new HashSet<>(
                matchingResult.getExcludedStudentIds()
        );

        List<ExcludedStudentResponse> excludedStudents =
                new ArrayList<>();

        for (FormationStudent selection : selectedStudents) {

            Student student = selection.getStudent();

            if (excludedIds.contains(student.getId())) {

                selection.markAsExcluded(EXCLUSION_REASON);

                excludedStudents.add(
                        new ExcludedStudentResponse(
                                student.getId(),
                                student.getName(),
                                EXCLUSION_REASON
                        )
                );

            } else {

                selection.clearExclusion();
            }
        }

        // stores the exclusion information
        formationStudentRepository.saveAll(selectedStudents);

        List<StudyGroupResponse> groupResponses =
                new ArrayList<>();

        Set<Long> assignedStudentIds = new HashSet<>();

        // persists each generated group and its members
        for (MatchingGroupResult result : matchingResult.getGroups()) {

            BigDecimal score = BigDecimal.valueOf(result.getScore())
                    .setScale(4, RoundingMode.HALF_UP);

            StudyGroup group = new StudyGroup(
                    formation,
                    result.getGroupNumber(),
                    score
            );

            group = studyGroupRepository.save(group);

            List<GroupMember> members = new ArrayList<>();

            for (Long studentId : result.getStudentIds()) {

                Student student = studentsById.get(studentId);

                // verifies that the student belongs to the original selection
                if (student == null) {

                    throw new IllegalStateException(
                            "Matching returned an unselected student: "
                                    + studentId
                    );
                }

                // prevents excluded students from being assigned to groups
                if (excludedIds.contains(studentId)) {

                    throw new IllegalStateException(
                            "Matching assigned an excluded student: "
                                    + studentId
                    );
                }

                // prevents duplicate assignments within the formation
                if (!assignedStudentIds.add(studentId)) {

                    throw new IllegalStateException(
                            "Duplicate student assignment: " + studentId
                    );
                }

                members.add(new GroupMember(group, student));
            }

            groupMemberRepository.saveAll(members);

            groupResponses.add(
                    new StudyGroupResponse(
                            group.getId(),
                            group.getNumber(),
                            group.getScore(),
                            result.getStudentIds(),
                            result.getExplanation()
                    )
            );
        }

        // verifies that every eligible student has been assigned
        Set<Long> expectedStudentIds = new HashSet<>(studentIds);

        expectedStudentIds.removeAll(excludedIds);

        if (!assignedStudentIds.equals(expectedStudentIds)) {

            throw new IllegalStateException(
                    "Not all eligible students were assigned to groups"
            );
        }

        // returns the generated formation with its groups and exclusions
        return new FormationResponse(
                formation.getId(),
                formation.getName(),
                formation.getStrategy(),
                formation.getCreatedAt(),
                formation.getCreatedBy(),
                studentIds,
                excludedStudents,
                groupResponses
        ).withActivity(formation);
    }

        // retrieves a summary of all existing formations
    @Transactional(readOnly = true)
    public List<FormationSummaryResponse> getFormations() {

        List<Formation> formations =
                formationRepository.findAllByOrderByCreatedAtDescIdDesc();

        List<FormationSummaryResponse> responses =
                new ArrayList<>();

        // creator names are read once for all formations
        Map<Long, String> creatorNames = findCreatorNames(formations);
        
        for (Formation formation : formations) {

            Long formationId = formation.getId();

            List<FormationStudent> selectedStudents =
                    formationStudentRepository
                            .findByFormationIdOrderByStudentIdAsc(formationId);

            List<StudyGroup> groups =
                    studyGroupRepository
                            .findByFormationIdOrderByNumberAsc(formationId);

            int excludedCount = 0;

            for (FormationStudent selection : selectedStudents) {

                if (selection.isExcluded()) {
                    excludedCount++;
                }
            }

            responses.add(
                    new FormationSummaryResponse(
                            formation.getId(),
                            formation.getName(),
                            formation.getStrategy(),
                            formation.getCreatedAt(),
                            formation.getCreatedBy(),
                            selectedStudents.size(),
                            excludedCount,
                            groups.size(),
                            creatorNames.get(formation.getCreatedBy())
                    ).withActivity(formation)
            );
        }

        return responses;
    }

        // maps the creator ids of the formations to the creators' display names
    private Map<Long, String> findCreatorNames(List<Formation> formations) {
        Set<Long> creatorIds = new HashSet<>();
        for (Formation formation : formations) {
            if (formation.getCreatedBy() != null) {
                creatorIds.add(formation.getCreatedBy());
            }
        }
        Map<Long, String> names = new HashMap<>();
        for (User user : userRepository.findAllById(creatorIds)) {
            // users without a name are shown by email
            String name = user.getName();
            names.put(user.getId(), name == null || name.isBlank() ? user.getEmail() : name);
        }
        return names;
    }

    @Transactional(readOnly = true)
    public List<Long> getEligibleStudentIds() {
        return matchingService.getEligibleStudentIds();
    }

    // retrieves a specific formation with its groups and members
    @Transactional(readOnly = true)
    public FormationResponse getFormation(Long formationId) {

        if (formationId == null || formationId <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid formation ID"
            );
        }

        // retrieves the requested formation
        Formation formation = formationRepository
                .findById(formationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Formation not found: " + formationId
                ));

        List<FormationStudent> selectedStudents =
                formationStudentRepository
                        .findByFormationIdOrderByStudentIdAsc(formationId);

        List<Long> selectedStudentIds = new ArrayList<>();

        List<ExcludedStudentResponse> excludedStudents =
                new ArrayList<>();

        // retrieves the selected and excluded students
        for (FormationStudent selection : selectedStudents) {

            Student student = selection.getStudent();

            selectedStudentIds.add(student.getId());

            if (selection.isExcluded()) {

                excludedStudents.add(
                        new ExcludedStudentResponse(
                                student.getId(),
                                student.getName(),
                                selection.getExclusionReason()
                        )
                );
            }
        }

        List<StudyGroup> groups =
                studyGroupRepository
                        .findByFormationIdOrderByNumberAsc(formationId);

        List<GroupMember> members =
                groupMemberRepository
                        .findByFormationIdOrderByStudentIdAsc(formationId);

        Map<Long, List<Long>> membersByGroup = new HashMap<>();

        // organizes the student identifiers by group
        for (GroupMember member : members) {

            Long groupId = member.getGroup().getId();

            membersByGroup
                    .computeIfAbsent(groupId, id -> new ArrayList<>())
                    .add(member.getStudent().getId());
        }

        List<StudyGroupResponse> groupResponses =
                new ArrayList<>();

        // builds the response for each persisted group
        for (StudyGroup group : groups) {

            List<Long> memberIds = membersByGroup.getOrDefault(
                    group.getId(),
                    List.of()
            );

            groupResponses.add(
                    new StudyGroupResponse(
                            group.getId(),
                            group.getNumber(),
                            group.getScore(),
                            memberIds,
                            memberIds.isEmpty() ? null : matchingService.explainSavedGroup(memberIds, formation.getStrategy())
                    )
            );
        }

        // returns the complete persisted formation
        return new FormationResponse(
                formation.getId(),
                formation.getName(),
                formation.getStrategy(),
                formation.getCreatedAt(),
                formation.getCreatedBy(),
                selectedStudentIds,
                excludedStudents,
                groupResponses
        ).withActivity(formation);
    }
    
    // validates the information required to create a formation
    private void validateCreateRequest(CreateFormationRequest request) {

        if (request == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Formation request is required"
            );
        }

        if (request.getName() == null
                || request.getName().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Formation name is required"
            );
        }

        if (request.getName().length() > 255) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Formation name cannot exceed 255 characters"
            );
        }

        if (request.getStrategy() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Matching strategy is required"
            );
        }

        if (request.getStudentIds() == null
                || request.getStudentIds().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one student must be selected"
            );
        }

        Set<Long> uniqueStudentIds = new HashSet<>();

        for (Long studentId : request.getStudentIds()) {

            if (studentId == null || studentId <= 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid student ID"
                );
            }

            // prevents duplicate student selections
            if (!uniqueStudentIds.add(studentId)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate student ID: " + studentId
                );
            }
        }
    }

    // retrieves the authenticated user responsible for the formation
    private User findCreator(String creatorEmail) {

        if (creatorEmail == null || creatorEmail.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required"
            );
        }

        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"
                ));

        if (!creator.isActive()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User account is inactive"
            );
        }

        // restricts formation creation to administrators and teachers
        if (!"ADMIN".equals(creator.getRole().name())
                && !"TEACHER".equals(creator.getRole().name())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only administrators and teachers can create formations"
            );
        }

        return creator;
    }
}