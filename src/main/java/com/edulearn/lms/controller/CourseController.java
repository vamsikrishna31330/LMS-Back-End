package com.edulearn.lms.controller;

import com.edulearn.lms.model.Course;
import com.edulearn.lms.service.CourseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(courseService.getAllCourses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCourseById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(courseService.getCourseById(id));
        } catch (Exception e) {
            return ResponseEntity.status(404).body(Map.of("error", "Course not found"));
        }
    }

    @PostMapping
    public ResponseEntity<?> createCourse(@RequestBody Map<String, Object> body, Authentication auth) {
        Map<String, Object> user = getUserInfo(auth);
        String role = (String) user.get("role");
        if (!"instructor".equals(role) && !"admin".equals(role)) {
            return ResponseEntity.status(403).body(Map.of("error", "Instructor access required"));
        }
        Long instructorId = ((Number) user.get("id")).longValue();
        Map<String, Object> result = courseService.createCourse(
                (String) body.get("title"),
                (String) body.get("description"),
                (String) body.get("duration"),
                instructorId
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCourse(@PathVariable Long id,
                                          @RequestBody Map<String, Object> body,
                                          Authentication auth) {
        Map<String, Object> user = getUserInfo(auth);
        String role = (String) user.get("role");
        if (!"instructor".equals(role) && !"admin".equals(role)) {
            return ResponseEntity.status(403).body(Map.of("error", "Unauthorized"));
        }
        courseService.updateCourse(id, body);
        return ResponseEntity.ok(Map.of("message", "Course updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCourse(@PathVariable Long id, Authentication auth) {
        Map<String, Object> user = getUserInfo(auth);
        String role = (String) user.get("role");
        if (!"instructor".equals(role) && !"admin".equals(role)) {
            return ResponseEntity.status(403).body(Map.of("error", "Unauthorized"));
        }
        courseService.deleteCourse(id);
        return ResponseEntity.ok(Map.of("message", "Course deleted"));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> getUserInfo(Authentication auth) {
        return (Map<String, Object>) auth.getPrincipal();
    }
}
