package upt.group5.studymatch.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import upt.group5.studymatch.dto.PasswordChangeRequestDTO;
import upt.group5.studymatch.dto.UserCreateRequestDTO;
import upt.group5.studymatch.dto.UserResponseDTO;
import upt.group5.studymatch.dto.UserUpdateRequestDTO;
import upt.group5.studymatch.service.UserService;

// ADMIN-only endpoints (see docs/auth.md)
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponseDTO> getAllUsers() {
        return userService.getAllUsers();
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(
            @RequestBody UserCreateRequestDTO request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userService.createUser(request));
    }

    @PutMapping("/{id}")
    public UserResponseDTO updateUser(
            @PathVariable Long id,
            @RequestBody UserUpdateRequestDTO request,
            Principal principal) {

        // the authenticated admin is identified by the email in the token
        String currentUserEmail =
                principal != null ? principal.getName() : null;

        return userService.updateUser(id, request, currentUserEmail);
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<Void> changePassword(
            @PathVariable Long id,
            @RequestBody PasswordChangeRequestDTO request) {

        userService.changePassword(id, request);

        return ResponseEntity.noContent().build();
    }
}