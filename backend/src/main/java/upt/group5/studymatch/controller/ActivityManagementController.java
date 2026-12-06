package upt.group5.studymatch.controller;

import java.security.Principal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import upt.group5.studymatch.service.ActivityManagementService;

@RestController
@RequestMapping("/api/formations/{formationId}/activity")
public class ActivityManagementController {
    private final ActivityManagementService activities;
    public ActivityManagementController(ActivityManagementService activities) { this.activities = activities; }
    public record LinkUnit(@NotNull @Positive Long courseUnitId) {}
    public record ChangeStatus(@NotNull Boolean completed) {}

    @PutMapping("/unit")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void link(@PathVariable Long formationId, @Valid @RequestBody LinkUnit request, Principal principal) {
        activities.attach(formationId, request.courseUnitId(), principal == null ? null : principal.getName());
    }

    @PutMapping("/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void status(@PathVariable Long formationId, @Valid @RequestBody ChangeStatus request, Principal principal) {
        activities.setCompleted(formationId, request.completed(), principal == null ? null : principal.getName());
    }
}
