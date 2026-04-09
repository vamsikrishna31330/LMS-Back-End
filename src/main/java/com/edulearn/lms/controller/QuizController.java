package com.edulearn.lms.controller;

import com.edulearn.lms.model.QuizAttempt;
import com.edulearn.lms.service.QuizService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping("/api/modules/{moduleId}/quiz")
    public ResponseEntity<?> getQuizByModule(@PathVariable Long moduleId) {
        return ResponseEntity.ok(quizService.getQuizByModule(moduleId));
    }

    @GetMapping("/api/quizzes/{quizId}/questions")
    public ResponseEntity<?> getQuestions(@PathVariable Long quizId) {
        return ResponseEntity.ok(quizService.getQuestions(quizId));
    }

    @PostMapping("/api/quiz-attempts")
    public ResponseEntity<?> submitAttempt(@RequestBody Map<String, Object> body, Authentication auth) {
        Map<String, Object> user = getUserInfo(auth);
        Long studentId = ((Number) user.get("id")).longValue();
        Long quizId = ((Number) body.get("quiz_id")).longValue();
        Integer score = ((Number) body.get("score")).intValue();

        QuizAttempt attempt = quizService.submitAttempt(studentId, quizId, score);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("id", attempt.getId(), "message", "Attempt recorded"));
    }

    @GetMapping("/api/quiz-attempts/{studentId}/{quizId}")
    public ResponseEntity<?> getAttempts(@PathVariable Long studentId, @PathVariable Long quizId) {
        return ResponseEntity.ok(quizService.getAttempts(studentId, quizId));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> getUserInfo(Authentication auth) {
        return (Map<String, Object>) auth.getPrincipal();
    }
}
