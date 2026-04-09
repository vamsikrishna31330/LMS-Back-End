package com.edulearn.lms.service;

import com.edulearn.lms.model.Course;
import com.edulearn.lms.repository.CourseRepository;
import com.edulearn.lms.repository.EnrollmentRepository;
import com.edulearn.lms.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    public CourseService(CourseRepository courseRepository,
                         UserRepository userRepository,
                         EnrollmentRepository enrollmentRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public List<Course> getAllCourses() {
        List<Course> courses = courseRepository.findAllByOrderByCreatedAtDesc();
        courses.forEach(this::populateTransientFields);
        return courses;
    }

    public Course getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
        populateTransientFields(course);
        return course;
    }

    public Map<String, Object> createCourse(String title, String description, String duration, Long instructorId) {
        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
        }

        Course course = Course.builder()
                .title(title)
                .description(description != null ? description : "")
                .duration(duration != null ? duration : "")
                .instructorId(instructorId)
                .status("active")
                .build();

        Course saved = courseRepository.save(course);
        return Map.of("id", saved.getId(), "message", "Course created");
    }

    public void updateCourse(Long id, Map<String, Object> updates) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));

        if (updates.containsKey("title")) {
            course.setTitle((String) updates.get("title"));
        }
        if (updates.containsKey("description")) {
            course.setDescription((String) updates.get("description"));
        }
        if (updates.containsKey("duration")) {
            course.setDuration((String) updates.get("duration"));
        }
        if (updates.containsKey("status")) {
            course.setStatus((String) updates.get("status"));
        }

        courseRepository.save(course);
    }

    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }

    private void populateTransientFields(Course course) {
        if (course.getInstructorId() != null) {
            userRepository.findById(course.getInstructorId())
                    .ifPresent(u -> course.setInstructorName(u.getName()));
        }

        course.setStudents((int) enrollmentRepository.countByCourseId(course.getId()));
    }
}