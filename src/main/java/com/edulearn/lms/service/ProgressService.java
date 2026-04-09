package com.edulearn.lms.service;

import com.edulearn.lms.model.LessonProgress;
import com.edulearn.lms.repository.LessonProgressRepository;
import com.edulearn.lms.repository.LessonRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProgressService {

    private final LessonProgressRepository lessonProgressRepository;
    private final LessonRepository lessonRepository;

    public ProgressService(LessonProgressRepository lessonProgressRepository,
                           LessonRepository lessonRepository) {
        this.lessonProgressRepository = lessonProgressRepository;
        this.lessonRepository = lessonRepository;
    }

    public Map<String, Object> getProgress(Long courseId, Long studentId) {
        List<LessonProgress> completed = lessonProgressRepository.findByStudentIdAndCourseId(studentId, courseId);
        long totalLessons = lessonRepository.countByCourseId(courseId);

        double percentage = totalLessons == 0
                ? 0.0
                : (completed.size() * 100.0) / totalLessons;

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("course_id", courseId);
        response.put("student_id", studentId);
        response.put("completed_lessons", completed.size());
        response.put("total_lessons", totalLessons);
        response.put("percentage", Math.round(percentage * 100.0) / 100.0);
        return response;
    }

    public Map<String, Object> getPercentage(Long courseId, Long studentId) {
        long completed = lessonProgressRepository.countCompletedByStudentAndCourse(studentId, courseId);
        long totalLessons = lessonRepository.countByCourseId(courseId);

        double percentage = totalLessons == 0
                ? 0.0
                : (completed * 100.0) / totalLessons;

        return Map.of("percentage", Math.round(percentage * 100.0) / 100.0);
    }

    public void markComplete(Long studentId, Long lessonId) {
        if (lessonProgressRepository.existsByStudentIdAndLessonId(studentId, lessonId)) {
            return;
        }

        LessonProgress progress = LessonProgress.builder()
                .studentId(studentId)
                .lessonId(lessonId)
                .build();

        lessonProgressRepository.save(progress);
    }
}