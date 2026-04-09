package com.edulearn.lms.service;

import com.edulearn.lms.model.Enrollment;
import com.edulearn.lms.repository.CourseRepository;
import com.edulearn.lms.repository.EnrollmentRepository;
import com.edulearn.lms.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             CourseRepository courseRepository,
                             UserRepository userRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    public List<Enrollment> getMyEnrollments(Long userId) {
        List<Enrollment> enrollments = enrollmentRepository.findByUserId(userId);

        enrollments.forEach(e -> {
            courseRepository.findById(e.getCourseId()).ifPresent(course -> {
                e.setTitle(course.getTitle());
                e.setDescription(course.getDescription());
                e.setStatus(course.getStatus());

                if (course.getInstructorId() != null) {
                    userRepository.findById(course.getInstructorId())
                            .ifPresent(u -> e.setInstructorName(u.getName()));
                }
            });
        });

        return enrollments;
    }

    public void enroll(Long userId, Long courseId) {
        if (enrollmentRepository.existsByUserIdAndCourseId(userId, courseId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already enrolled");
        }

        Enrollment enrollment = Enrollment.builder()
                .userId(userId)
                .courseId(courseId)
                .progress(0)
                .build();

        enrollmentRepository.save(enrollment);
    }

    public void updateProgress(Long userId, Long courseId, Integer progress) {
        Enrollment enrollment = enrollmentRepository.findByUserIdAndCourseId(userId, courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enrollment not found"));

        enrollment.setProgress(progress);
        enrollmentRepository.save(enrollment);
    }
}