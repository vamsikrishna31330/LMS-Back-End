package com.edulearn.lms.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "enrollments", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "course_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    @JsonProperty("user_id")
    private Long userId;

    @Column(name = "course_id", nullable = false)
    @JsonProperty("course_id")
    private Long courseId;

    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer progress;

    @Column(name = "enrolled_at", updatable = false)
    @JsonProperty("enrolled_at")
    private LocalDateTime enrolledAt;

    @Transient
    private String title;

    @Transient
    private String description;

    @Transient
    private String duration;

    @Transient
    private String status;

    @Transient
    @JsonProperty("instructor_name")
    private String instructorName;

    @PrePersist
    protected void onCreate() {
        enrolledAt = LocalDateTime.now();
        if (progress == null) {
            progress = 0;
        }
    }
}