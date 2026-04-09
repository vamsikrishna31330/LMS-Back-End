package com.edulearn.lms.controller;

import com.edulearn.lms.model.Lesson;
import com.edulearn.lms.service.LessonService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping("/api/modules/{moduleId}/lessons")
    public ResponseEntity<List<Lesson>> getLessonsByModule(@PathVariable Long moduleId) {
        return ResponseEntity.ok(lessonService.getLessonsByModule(moduleId));
    }

    @GetMapping("/api/lessons/{id}")
    public ResponseEntity<?> getLessonById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(lessonService.getLessonById(id));
        } catch (Exception e) {
            return ResponseEntity.status(404).body(Map.of("error", "Lesson not found"));
        }
    }
}
