package com.englishknowledgemap.lesson;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "lessons")
public class Lesson {

    @Id private String id;
    @Column(name = "owner_key") private String ownerKey;
    @Column(name = "created_by") private Long createdBy;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private LessonSource source;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private LessonStatus status;
    @Column(nullable = false, length = 120) private String title;
    @Column(nullable = false, length = 500) private String description;
    @Column(name = "teacher_name") private String teacherName;
    @Column(nullable = false) private int progress;
    @Column(name = "words_count", nullable = false) private int wordsCount;
    @Column(name = "exercises_count", nullable = false) private int exercisesCount;
    @Column(name = "due_date") private LocalDate dueDate;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    @Column(name = "published_at") private Instant publishedAt;
    @Column(name = "practice_available", nullable = false) private boolean practiceAvailable;
    @Column(name = "vocabulary_topic_id") private String vocabularyTopicId;
    @Column(name = "grammar_topic_id") private String grammarTopicId;

    protected Lesson() {}

    public static Lesson personal(String id, String ownerKey, String title, String description) {
        Lesson lesson = new Lesson();
        lesson.id = id;
        lesson.ownerKey = ownerKey;
        lesson.source = LessonSource.PERSONAL;
        lesson.status = LessonStatus.NEW;
        lesson.title = title;
        lesson.description = description;
        lesson.progress = 0;
        lesson.wordsCount = 0;
        lesson.exercisesCount = 0;
        lesson.createdAt = Instant.now();
        lesson.updatedAt = lesson.createdAt;
        lesson.practiceAvailable = false;
        return lesson;
    }

    static Lesson publishedQuiz(String id, long teacherId, String title, String description,
            int questionCount, Instant now) {
        Lesson lesson = new Lesson();
        lesson.id = id;
        lesson.createdBy = teacherId;
        lesson.source = LessonSource.TEACHER;
        lesson.status = LessonStatus.NEW;
        lesson.title = title;
        lesson.description = description;
        lesson.exercisesCount = questionCount;
        lesson.createdAt = now;
        lesson.updatedAt = now;
        lesson.publishedAt = now;
        return lesson;
    }

    public void update(String title, String description) {
        if (title != null) this.title = title;
        if (description != null) this.description = description;
        updatedAt = Instant.now();
    }

    public void complete() {
        status = LessonStatus.COMPLETED;
        progress = 100;
        updatedAt = Instant.now();
    }

    public String getId() { return id; }
    public String getOwnerKey() { return ownerKey; }
    public Long getCreatedBy() { return createdBy; }
    public LessonSource getSource() { return source; }
    public LessonStatus getStatus() { return status; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getTeacherName() { return teacherName; }
    public int getProgress() { return progress; }
    public int getWordsCount() { return wordsCount; }
    public int getExercisesCount() { return exercisesCount; }
    public LocalDate getDueDate() { return dueDate; }
    public Instant getUpdatedAt() { return updatedAt; }
    public boolean isPracticeAvailable() { return practiceAvailable; }
    public String getVocabularyTopicId() { return vocabularyTopicId; }
    public String getGrammarTopicId() { return grammarTopicId; }
}
