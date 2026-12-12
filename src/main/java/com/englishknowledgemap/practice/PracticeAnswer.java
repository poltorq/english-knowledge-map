package com.englishknowledgemap.practice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "practice_answers")
public class PracticeAnswer {
    @Id private String id;
    @Column(name = "session_id", nullable = false) private String sessionId;
    @Column(name = "exercise_id", nullable = false) private String exerciseId;
    @Column(name = "selected_option_id") private String selectedOptionId;
    private Boolean correct;
    @Column(name = "hint_used", nullable = false) private boolean hintUsed;
    @Column(name = "answered_at") private Instant answeredAt;

    protected PracticeAnswer() {}

    public static PracticeAnswer forExercise(String sessionId, String exerciseId) {
        PracticeAnswer answer = new PracticeAnswer();
        answer.id = UUID.randomUUID().toString();
        answer.sessionId = sessionId;
        answer.exerciseId = exerciseId;
        return answer;
    }

    public void markHintUsed() { hintUsed = true; }

    public void check(String selectedOptionId, boolean correct) {
        if (isAnswered()) throw new IllegalStateException("Answer is already checked");
        this.selectedOptionId = selectedOptionId;
        this.correct = correct;
        this.answeredAt = Instant.now();
    }

    public String getSessionId() { return sessionId; }
    public String getExerciseId() { return exerciseId; }
    public String getSelectedOptionId() { return selectedOptionId; }
    public Boolean getCorrect() { return correct; }
    public boolean isHintUsed() { return hintUsed; }
    public Instant getAnsweredAt() { return answeredAt; }
    public boolean isAnswered() { return answeredAt != null; }
}
