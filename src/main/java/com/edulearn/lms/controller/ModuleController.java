package com.edulearn.lms.controller;

import com.edulearn.lms.model.Module;
import com.edulearn.lms.service.ModuleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class ModuleController {

    private final ModuleService moduleService;

    public ModuleController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @GetMapping("/api/courses/{courseId}/modules")
    public ResponseEntity<List<Module>> getModulesByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(moduleService.getModulesByCourse(courseId));
    }

    @GetMapping("/api/modules/{id}")
    public ResponseEntity<?> getModuleById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(moduleService.getModuleById(id));
        } catch (Exception e) {
            return ResponseEntity.status(404).body(Map.of("error", "Module not found"));
        }
    }
}
