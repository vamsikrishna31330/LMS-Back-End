package com.edulearn.lms.controller;

import com.edulearn.lms.service.EnrollmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/my")
    public ResponseEntity<?> getMyEnrollments(Authentication auth) {
        Long userId = ((Number) getUserInfo(auth).get("id")).longValue();
        return ResponseEntity.ok(enrollmentService.getMyEnrollments(userId));
    }

    @PostMapping
    public ResponseEntity<?> enroll(@RequestBody Map<String, Object> body, Authentication auth) {
        Long userId = ((Number) getUserInfo(auth).get("id")).longValue();
        Long courseId = ((Number) body.get("courseId")).longValue();
        try {
            enrollmentService.enroll(userId, courseId);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Enrolled successfully"));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("error", e.getReason()));
        }
    }

    @PutMapping("/{courseId}/progress")
    public ResponseEntity<?> updateProgress(@PathVariable Long courseId,
                                            @RequestBody Map<String, Object> body,
                                            Authentication auth) {
        Long userId = ((Number) getUserInfo(auth).get("id")).longValue();
        Integer progress = ((Number) body.get("progress")).intValue();
        enrollmentService.updateProgress(userId, courseId, progress);
        return ResponseEntity.ok(Map.of("message", "Progress updated"));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> getUserInfo(Authentication auth) {
        return (Map<String, Object>) auth.getPrincipal();
    }
}
