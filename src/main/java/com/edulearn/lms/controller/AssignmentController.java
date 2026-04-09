package com.edulearn.lms.controller;

import com.edulearn.lms.service.AssignmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping
    public ResponseEntity<?> getAssignments(Authentication auth) {
        Map<String, Object> user = getUserInfo(auth);
        String role = (String) user.get("role");
        Long userId = ((Number) user.get("id")).longValue();

        if ("instructor".equals(role) || "admin".equals(role)) {
            return ResponseEntity.ok(assignmentService.getAssignmentsForInstructor(userId));
        } else {
            return ResponseEntity.ok(assignmentService.getAssignmentsForStudent(userId));
        }
    }

    @PostMapping
    public ResponseEntity<?> createAssignment(@RequestBody Map<String, Object> body, Authentication auth) {
        Map<String, Object> user = getUserInfo(auth);
        String role = (String) user.get("role");
        if (!"instructor".equals(role) && !"admin".equals(role)) {
            return ResponseEntity.status(403).body(Map.of("error", "Instructor access required"));
        }
        Long instructorId = ((Number) user.get("id")).longValue();
        Map<String, Object> result = assignmentService.createAssignment(
                (String) body.get("title"),
                ((Number) body.get("course_id")).longValue(),
                instructorId,
                (String) body.get("due_date")
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> getUserInfo(Authentication auth) {
        return (Map<String, Object>) auth.getPrincipal();
    }
}
