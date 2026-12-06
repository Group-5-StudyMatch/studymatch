package upt.group5.studymatch.controller;

import java.security.Principal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import upt.group5.studymatch.service.StudentWorkspaceService;

@RestController
@RequestMapping("/api/me")
public class StudentWorkspaceController {
    private final StudentWorkspaceService workspace;
    public StudentWorkspaceController(StudentWorkspaceService workspace) { this.workspace = workspace; }

    public record SendMessage(@NotBlank @Size(max = 2000) String body) {}

    @GetMapping("/activities")
    public StudentWorkspaceService.Workspace activities(Principal principal) {
        return workspace.workspace(principal == null ? null : principal.getName());
    }

    @GetMapping("/groups/{groupId}/messages")
    public StudentWorkspaceService.Conversation messages(Principal principal, @PathVariable Long groupId) {
        return workspace.conversation(principal == null ? null : principal.getName(), groupId);
    }

    @PostMapping("/groups/{groupId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public StudentWorkspaceService.Message send(Principal principal, @PathVariable Long groupId,
            @Valid @RequestBody SendMessage request) {
        return workspace.send(principal == null ? null : principal.getName(), groupId, request.body());
    }
}
