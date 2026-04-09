package com.edulearn.lms.repository;

import com.edulearn.lms.model.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {
    Optional<LessonProgress> findByStudentIdAndLessonId(Long studentId, Long lessonId);
    boolean existsByStudentIdAndLessonId(Long studentId, Long lessonId);

    @Query("SELECT lp FROM LessonProgress lp " +
           "JOIN Lesson l ON lp.lessonId = l.id " +
           "JOIN Module m ON l.moduleId = m.id " +
           "WHERE lp.studentId = :studentId AND m.courseId = :courseId")
    List<LessonProgress> findByStudentIdAndCourseId(Long studentId, Long courseId);

    @Query("SELECT COUNT(lp) FROM LessonProgress lp " +
           "JOIN Lesson l ON lp.lessonId = l.id " +
           "JOIN Module m ON l.moduleId = m.id " +
           "WHERE lp.studentId = :studentId AND m.courseId = :courseId")
    long countCompletedByStudentAndCourse(Long studentId, Long courseId);
}
