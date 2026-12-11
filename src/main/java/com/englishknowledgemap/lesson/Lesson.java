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
    @Enumerated(EnumType.STRING) @Column(nullable = false) private LessonSource source;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private LessonStatus status;
    @Column(nullable = false, length = 120) private String title;
    @Column(nullable = false, length = 500) private String description;
    @Column(name = "teacher_name") private String teacherName;
    @Column(nullable = false) private int progress;
    @Column(name = "words_count", nullable = false) private int wordsCount;
    @Column(name = "exercises_count", nullable = false) private int exercisesCount;
    @Column(name = "due_date") private LocalDate dueDate;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    @Column(name = "practice_available", nullable = false) private boolean practiceAvailable;
    @Column(name = "vocabulary_topic_id") private String vocabularyTopicId;
    @Column(name = "grammar_topic_id") private String grammarTopicId;

    protected Lesson() {}

    public String getId() { return id; }
    public String getOwnerKey() { return ownerKey; }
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
