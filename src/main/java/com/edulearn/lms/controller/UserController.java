package com.edulearn.lms.controller;

import com.edulearn.lms.model.User;
import com.edulearn.lms.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<?> getAllUsers(Authentication auth) {
        Map<String, Object> currentUser = getUserInfo(auth);
        if (!"admin".equals(currentUser.get("role"))) {
            return ResponseEntity.status(403).body(Map.of("error", "Admin access required"));
        }
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        try {
            User user = userService.getUserById(id);
            // Return only specific fields matching Express response
            return ResponseEntity.ok(Map.of(
                    "id", user.getId(),
                    "name", user.getName(),
                    "email", user.getEmail(),
                    "role", user.getRole(),
                    "phone", user.getPhone() != null ? user.getPhone() : "",
                    "bio", user.getBio() != null ? user.getBio() : ""
            ));
        } catch (Exception e) {
            return ResponseEntity.status(404).body(Map.of("error", "User not found"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id,
                                        @RequestBody Map<String, Object> body,
                                        Authentication auth) {
        Map<String, Object> currentUser = getUserInfo(auth);
        Long currentUserId = ((Number) currentUser.get("id")).longValue();
        if (!currentUserId.equals(id) && !"admin".equals(currentUser.get("role"))) {
            return ResponseEntity.status(403).body(Map.of("error", "Unauthorized"));
        }
        userService.updateUser(id, body);
        return ResponseEntity.ok(Map.of("message", "Profile updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id, Authentication auth) {
        Map<String, Object> currentUser = getUserInfo(auth);
        if (!"admin".equals(currentUser.get("role"))) {
            return ResponseEntity.status(403).body(Map.of("error", "Admin access required"));
        }
        userService.deleteUser(id);
        return ResponseEntity.ok(Map.of("message", "User deleted"));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> getUserInfo(Authentication auth) {
        return (Map<String, Object>) auth.getPrincipal();
    }
}
