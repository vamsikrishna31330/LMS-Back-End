package com.edulearn.lms.repository;

import com.edulearn.lms.model.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByInstructorIdOrderByCreatedAtDesc(Long instructorId);
    List<Assignment> findByCourseIdInOrderByDueDateAsc(List<Long> enrolledCourseIds); // FIX: was List<Object>
}
