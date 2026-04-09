package com.edulearn.lms.controller;

import com.edulearn.lms.service.ProgressService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class ProgressController {

    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @GetMapping("/api/courses/{courseId}/progress/{studentId}")
    public ResponseEntity<?> getProgress(@PathVariable Long courseId, @PathVariable Long studentId) {
        return ResponseEntity.ok(progressService.getProgress(courseId, studentId));
    }

    @GetMapping("/api/courses/{courseId}/progress/{studentId}/percentage")
    public ResponseEntity<?> getPercentage(@PathVariable Long courseId, @PathVariable Long studentId) {
        return ResponseEntity.ok(progressService.getPercentage(courseId, studentId));
    }

    @PostMapping("/api/progress")
    public ResponseEntity<?> markComplete(@RequestBody Map<String, Object> body) {
        Long studentId = ((Number) body.get("student_id")).longValue();
        Long lessonId = ((Number) body.get("lesson_id")).longValue();
        progressService.markComplete(studentId, lessonId);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Progress recorded"));
    }
}
