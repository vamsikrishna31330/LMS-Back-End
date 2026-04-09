package com.edulearn.lms.service;

import com.edulearn.lms.model.Assignment;
import com.edulearn.lms.model.Submission;
import com.edulearn.lms.repository.AssignmentRepository;
import com.edulearn.lms.repository.CourseRepository;
import com.edulearn.lms.repository.SubmissionRepository;
import com.edulearn.lms.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public SubmissionService(SubmissionRepository submissionRepository,
                             AssignmentRepository assignmentRepository,
                             CourseRepository courseRepository,
                             UserRepository userRepository) {
        this.submissionRepository = submissionRepository;
        this.assignmentRepository = assignmentRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    public List<Map<String, Object>> getSubmissionsForInstructor(Long instructorId) {
        List<Assignment> assignments = assignmentRepository.findByInstructorIdOrderByCreatedAtDesc(instructorId);
        List<Long> assignmentIds = assignments.stream().map(Assignment::getId).toList();

        if (assignmentIds.isEmpty()) {
            return List.of();
        }

        List<Submission> submissions = submissionRepository.findByAssignmentIdIn(assignmentIds);
        List<Map<String, Object>> result = new ArrayList<>();

        Map<Long, Assignment> aMap = new HashMap<>();
        assignments.forEach(a -> aMap.put(a.getId(), a));

        for (Submission s : submissions) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", s.getId());
            map.put("assignment_id", s.getAssignmentId());
            map.put("student_id", s.getStudentId());
            map.put("file_name", s.getFileName());
            map.put("grade", s.getGrade());
            map.put("submitted_at", s.getSubmittedAt());
            map.put("graded_at", s.getGradedAt());

            Assignment a = aMap.get(s.getAssignmentId());
            if (a != null) {
                map.put("assignment_title", a.getTitle());
                map.put("due_date", a.getDueDate());

                courseRepository.findById(a.getCourseId())
                        .ifPresent(c -> map.put("course_title", c.getTitle()));
            }

            userRepository.findById(s.getStudentId())
                    .ifPresent(u -> map.put("student_name", u.getName()));

            result.add(map);
        }

        result.sort((a, b) -> {
            LocalDateTime ta = (LocalDateTime) a.get("submitted_at");
            LocalDateTime tb = (LocalDateTime) b.get("submitted_at");
            if (ta == null || tb == null) {
                return 0;
            }
            return tb.compareTo(ta);
        });

        return result;
    }

    public void submitAssignment(Long assignmentId, Long studentId, String fileName) {
        if (submissionRepository.existsByAssignmentIdAndStudentId(assignmentId, studentId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already submitted");
        }

        Submission submission = Submission.builder()
                .assignmentId(assignmentId)
                .studentId(studentId)
                .fileName(fileName)
                .build();

        submissionRepository.save(submission);
    }

    public void gradeSubmission(Long submissionId, String grade) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Submission not found"));

        submission.setGrade(grade);
        submission.setGradedAt(LocalDateTime.now());
        submissionRepository.save(submission);
    }
}