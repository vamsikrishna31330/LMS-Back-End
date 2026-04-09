package com.edulearn.lms.service;

import com.edulearn.lms.model.Quiz;
import com.edulearn.lms.model.QuizAttempt;
import com.edulearn.lms.model.QuizQuestion;
import com.edulearn.lms.repository.QuizAttemptRepository;
import com.edulearn.lms.repository.QuizQuestionRepository;
import com.edulearn.lms.repository.QuizRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    public QuizService(QuizRepository quizRepository,
                       QuizQuestionRepository quizQuestionRepository,
                       QuizAttemptRepository quizAttemptRepository) {
        this.quizRepository = quizRepository;
        this.quizQuestionRepository = quizQuestionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
    }

    public Quiz getQuizByModule(Long moduleId) {
        return quizRepository.findFirstByModuleId(moduleId).orElse(null);
    }

    public List<QuizQuestion> getQuestions(Long quizId) {
        return quizQuestionRepository.findByQuizId(quizId);
    }

    public QuizAttempt submitAttempt(Long studentId, Long quizId, Integer score) {
        QuizAttempt attempt = QuizAttempt.builder()
                .studentId(studentId)
                .quizId(quizId)
                .score(score)
                .build();

        return quizAttemptRepository.save(attempt);
    }

    public List<QuizAttempt> getAttempts(Long studentId, Long quizId) {
        return quizAttemptRepository.findByStudentIdAndQuizIdOrderByAttemptedAtDesc(studentId, quizId);
    }
}