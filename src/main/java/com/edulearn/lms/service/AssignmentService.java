package com.edulearn.lms.service;

import com.edulearn.lms.model.Assignment;
import com.edulearn.lms.model.Submission;
import com.edulearn.lms.repository.AssignmentRepository;
import com.edulearn.lms.repository.CourseRepository;
import com.edulearn.lms.repository.EnrollmentRepository;
import com.edulearn.lms.repository.SubmissionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SubmissionRepository submissionRepository;
    private final CourseRepository courseRepository;

    public AssignmentService(AssignmentRepository assignmentRepository,
                             EnrollmentRepository enrollmentRepository,
                             SubmissionRepository submissionRepository,
                             CourseRepository courseRepository) {
        this.assignmentRepository = assignmentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.submissionRepository = submissionRepository;
        this.courseRepository = courseRepository;
    }

    public List<Map<String, Object>> getAssignmentsForInstructor(Long instructorId) {
        List<Assignment> assignments = assignmentRepository.findByInstructorIdOrderByCreatedAtDesc(instructorId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Assignment a : assignments) {
            Map<String, Object> map = assignmentToMap(a);
            courseRepository.findById(a.getCourseId())
                    .ifPresent(c -> map.put("course_title", c.getTitle()));
            result.add(map);
        }

        return result;
    }

    public List<Map<String, Object>> getAssignmentsForStudent(Long studentId) {
        List<Long> enrolledCourseIds = enrollmentRepository.findByUserId(studentId)
                .stream()
                .map(e -> e.getCourseId())
                .toList();

        if (enrolledCourseIds.isEmpty()) {
            return List.of();
        }

        List<Assignment> assignments = assignmentRepository.findByCourseIdInOrderByDueDateAsc(enrolledCourseIds);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Assignment a : assignments) {
            Map<String, Object> map = assignmentToMap(a);

            courseRepository.findById(a.getCourseId())
                    .ifPresent(c -> map.put("course_title", c.getTitle()));

            Optional<Submission> sub = submissionRepository.findByAssignmentIdAndStudentId(a.getId(), studentId);

            if (sub.isPresent()) {
                Submission s = sub.get();
                map.put("submitted_file", s.getFileName());
                map.put("grade", s.getGrade());
                map.put("submitted_at", s.getSubmittedAt());
                map.put("status", s.getGrade() != null ? "graded" : "submitted");
            } else {
                map.put("status", "pending");
            }

            result.add(map);
        }

        return result;
    }

    public Map<String, Object> createAssignment(String title, Long courseId, Long instructorId, String dueDate) {
        if (title == null || courseId == null || dueDate == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Title, course_id, and due_date are required"
            );
        }

        Assignment assignment = Assignment.builder()
                .title(title)
                .courseId(courseId)
                .instructorId(instructorId)
                .dueDate(LocalDate.parse(dueDate))
                .build();

        Assignment saved = assignmentRepository.save(assignment);
        return Map.of("id", saved.getId(), "message", "Assignment created");
    }

    private Map<String, Object> assignmentToMap(Assignment a) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", a.getId());
        map.put("title", a.getTitle());
        map.put("course_id", a.getCourseId());
        map.put("instructor_id", a.getInstructorId());
        map.put("due_date", a.getDueDate());
        map.put("created_at", a.getCreatedAt());
        return map;
    }
}