package com.edulearn.lms.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "quiz_attempts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuizAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    @JsonProperty("student_id")
    private Long studentId;

    @Column(name = "quiz_id", nullable = false)
    @JsonProperty("quiz_id")
    private Long quizId;

    @Column(nullable = false)
    private Integer score;

    @Column(name = "attempted_at", updatable = false)
    @JsonProperty("attempted_at")
    private LocalDateTime attemptedAt;

    @PrePersist
    protected void onCreate() {
        attemptedAt = LocalDateTime.now();
    }
}