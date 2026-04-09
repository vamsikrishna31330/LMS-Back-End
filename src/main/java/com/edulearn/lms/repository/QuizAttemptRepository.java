package com.edulearn.lms.repository;

import com.edulearn.lms.model.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByStudentIdAndQuizIdOrderByAttemptedAtDesc(Long studentId, Long quizId);
}
