package upt.group5.studymatch.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import upt.group5.studymatch.dto.FormationSummaryResponse;
import upt.group5.studymatch.model.Formation;
import upt.group5.studymatch.model.FormationStrategy;
import upt.group5.studymatch.model.Role;
import upt.group5.studymatch.model.User;
import upt.group5.studymatch.repository.FormationRepository;
import upt.group5.studymatch.repository.FormationStudentRepository;
import upt.group5.studymatch.repository.GroupMemberRepository;
import upt.group5.studymatch.repository.StudentRepository;
import upt.group5.studymatch.repository.StudyGroupRepository;
import upt.group5.studymatch.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class FormationCreatorNameTest {

    @Mock
    private FormationRepository formationRepository;

    @Mock
    private FormationStudentRepository formationStudentRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudyGroupRepository studyGroupRepository;

    @Mock
    private GroupMemberRepository groupMemberRepository;

    @Mock
    private MatchingService matchingService;

    @InjectMocks
    private FormationService formationService;

    private User user(Long id, String name, String email) {
        User user = new User(email, "hash", Role.TEACHER);
        user.setId(id);
        user.setName(name);
        return user;
    }

    @Test
    void getFormationsReturnsTheCreatorName() {
        Formation formation = new Formation("Week 1", FormationStrategy.COMPLEMENTARY, 5L);
        when(formationRepository.findAllByOrderByCreatedAtDescIdDesc())
                .thenReturn(List.of(formation));
        when(userRepository.findAllById(anyIterable()))
                .thenReturn(List.of(user(5L, "Ayse Teacher", "ayse@test.com")));

        List<FormationSummaryResponse> result = formationService.getFormations();

        assertEquals(1, result.size());
        assertEquals("Ayse Teacher", result.get(0).getCreatedByName());
    }

    @Test
    void getFormationsUsesTheEmailWhenTheCreatorHasNoName() {
        Formation formation = new Formation("Week 1", FormationStrategy.SIMILAR, 5L);
        when(formationRepository.findAllByOrderByCreatedAtDescIdDesc())
                .thenReturn(List.of(formation));
        when(userRepository.findAllById(anyIterable()))
                .thenReturn(List.of(user(5L, " ", "ayse@test.com")));

        List<FormationSummaryResponse> result = formationService.getFormations();

        assertEquals("ayse@test.com", result.get(0).getCreatedByName());
    }

    @Test
    void getFormationsReturnsNullNameWhenTheCreatorIsUnknown() {
        Formation formation = new Formation("Old", FormationStrategy.SIMILAR, null);
        when(formationRepository.findAllByOrderByCreatedAtDescIdDesc())
                .thenReturn(List.of(formation));
        when(userRepository.findAllById(anyIterable())).thenReturn(List.of());

        List<FormationSummaryResponse> result = formationService.getFormations();

        assertNull(result.get(0).getCreatedByName());
    }

    @Test
    void getFormationsDoesNotQueryUsersWhenThereAreNoFormations() {
        when(formationRepository.findAllByOrderByCreatedAtDescIdDesc())
                .thenReturn(List.of());
        when(userRepository.findAllById(anyIterable())).thenReturn(List.of());

        List<FormationSummaryResponse> result = formationService.getFormations();

        assertEquals(0, result.size());
        verify(formationStudentRepository, never()).findByFormationIdOrderByStudentIdAsc(
                org.mockito.ArgumentMatchers.anyLong());
    }
}