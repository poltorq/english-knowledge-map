package com.englishknowledgemap.practice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "practice_sessions")
public class PracticeSession {
    @Id private String id;
    @Column(name = "owner_key", nullable = false) private String ownerKey;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private PracticeMode mode;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private PracticeStatus status;
    @Column(name = "vocabulary_topic_id", nullable = false) private String vocabularyTopicId;
    @Column(name = "grammar_topic_id", nullable = false) private String grammarTopicId;
    @Column(name = "lesson_id") private String lessonId;
    @Column(name = "current_position", nullable = false) private int currentPosition;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "completed_at") private Instant completedAt;
    @Column(name = "cancelled_at") private Instant cancelledAt;

    protected PracticeSession() {}

    public static PracticeSession start(String id, String ownerKey, PracticeMode mode,
            String vocabularyTopicId, String grammarTopicId, String lessonId) {
        PracticeSession session = new PracticeSession();
        session.id = id;
        session.ownerKey = ownerKey;
        session.mode = mode;
        session.status = PracticeStatus.IN_PROGRESS;
        session.vocabularyTopicId = vocabularyTopicId;
        session.grammarTopicId = grammarTopicId;
        session.lessonId = lessonId;
        session.currentPosition = 1;
        session.createdAt = Instant.now();
        return session;
    }

    public String getId() { return id; }
    public String getOwnerKey() { return ownerKey; }
    public PracticeMode getMode() { return mode; }
    public PracticeStatus getStatus() { return status; }
    public String getVocabularyTopicId() { return vocabularyTopicId; }
    public String getGrammarTopicId() { return grammarTopicId; }
    public String getLessonId() { return lessonId; }
    public int getCurrentPosition() { return currentPosition; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getCompletedAt() { return completedAt; }
    public Instant getCancelledAt() { return cancelledAt; }

    public void advanceAfterAnswer(int totalExercises) {
        if (status != PracticeStatus.IN_PROGRESS) {
            throw new IllegalStateException("Practice session is not active");
        }
        if (currentPosition <= totalExercises) currentPosition++;
    }

    public void complete() {
        if (status == PracticeStatus.CANCELLED) throw new IllegalStateException("Cancelled session");
        if (status == PracticeStatus.IN_PROGRESS) {
            status = PracticeStatus.COMPLETED;
            completedAt = Instant.now();
        }
    }

    public void cancel() {
        if (status == PracticeStatus.COMPLETED) throw new IllegalStateException("Completed session");
        if (status == PracticeStatus.IN_PROGRESS) {
            status = PracticeStatus.CANCELLED;
            cancelledAt = Instant.now();
        }
    }
}
