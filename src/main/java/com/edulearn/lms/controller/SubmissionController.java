package com.edulearn.lms.controller;

import com.edulearn.lms.service.SubmissionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @GetMapping
    public ResponseEntity<?> getSubmissions(Authentication auth) {
        Map<String, Object> user = getUserInfo(auth);
        String role = (String) user.get("role");
        if (!"instructor".equals(role) && !"admin".equals(role)) {
            return ResponseEntity.status(403).body(Map.of("error", "Unauthorized"));
        }
        Long instructorId = ((Number) user.get("id")).longValue();
        return ResponseEntity.ok(submissionService.getSubmissionsForInstructor(instructorId));
    }

    @PostMapping
    public ResponseEntity<?> submitAssignment(@RequestBody Map<String, Object> body, Authentication auth) {
        Map<String, Object> user = getUserInfo(auth);
        Long studentId = ((Number) user.get("id")).longValue();
        Long assignmentId = ((Number) body.get("assignment_id")).longValue();
        String fileName = (String) body.get("file_name");
        try {
            submissionService.submitAssignment(assignmentId, studentId, fileName);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Submitted successfully"));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("error", e.getReason()));
        }
    }

    @PutMapping("/{id}/grade")
    public ResponseEntity<?> gradeSubmission(@PathVariable Long id,
                                             @RequestBody Map<String, Object> body,
                                             Authentication auth) {
        Map<String, Object> user = getUserInfo(auth);
        String role = (String) user.get("role");
        if (!"instructor".equals(role) && !"admin".equals(role)) {
            return ResponseEntity.status(403).body(Map.of("error", "Unauthorized"));
        }
        submissionService.gradeSubmission(id, (String) body.get("grade"));
        return ResponseEntity.ok(Map.of("message", "Grade submitted"));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> getUserInfo(Authentication auth) {
        return (Map<String, Object>) auth.getPrincipal();
    }
}
