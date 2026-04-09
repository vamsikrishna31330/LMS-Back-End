package com.edulearn.lms.repository;

import com.edulearn.lms.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByModuleIdOrderByOrderIndexAsc(Long moduleId);

    @Query("SELECT COUNT(l) FROM Lesson l JOIN Module m ON l.moduleId = m.id WHERE m.courseId = :courseId")
    long countByCourseId(Long courseId);
}
