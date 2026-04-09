package com.edulearn.lms.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "course_id", nullable = false)
    @JsonProperty("course_id")
    private Long courseId;

    @Column(name = "instructor_id", nullable = false)
    @JsonProperty("instructor_id")
    private Long instructorId;

    @Column(name = "due_date", nullable = false)
    @JsonProperty("due_date")
    private LocalDate dueDate;

    @Column(name = "created_at", updatable = false)
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @Transient
    @JsonProperty("course_title")
    private String courseTitle;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}