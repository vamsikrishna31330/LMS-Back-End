package com.edulearn.lms.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "submissions", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"assignment_id", "student_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assignment_id", nullable = false)
    @JsonProperty("assignment_id")
    private Long assignmentId;

    @Column(name = "student_id", nullable = false)
    @JsonProperty("student_id")
    private Long studentId;

    @Column(name = "file_name")
    @JsonProperty("file_name")
    private String fileName;

    @Column(length = 20)
    private String grade;

    @Column(name = "submitted_at", updatable = false)
    @JsonProperty("submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "graded_at")
    @JsonProperty("graded_at")
    private LocalDateTime gradedAt;

    @Transient
    @JsonProperty("assignment_title")
    private String assignmentTitle;

    @Transient
    @JsonProperty("due_date")
    private LocalDate dueDate;

    @Transient
    @JsonProperty("course_title")
    private String courseTitle;

    @Transient
    @JsonProperty("student_name")
    private String studentName;

    @PrePersist
    protected void onCreate() {
        submittedAt = LocalDateTime.now();
    }
}