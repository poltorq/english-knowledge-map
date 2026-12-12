package com.englishknowledgemap.lesson;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "lesson_assignments")
public class LessonAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lesson_id", nullable = false, length = 64)
    private String lessonId;

    @Column(name = "group_id")
    private Long groupId;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt;

    protected LessonAssignment() {}

    LessonAssignment(String lessonId, Long groupId, Long studentId, Instant assignedAt) {
        this.lessonId = lessonId;
        this.groupId = groupId;
        this.studentId = studentId;
        this.assignedAt = assignedAt;
    }
}
