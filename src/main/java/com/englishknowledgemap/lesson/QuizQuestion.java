package com.englishknowledgemap.lesson;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.ListIndexBase;

@Entity
@Table(name = "quiz_questions")
public class QuizQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lesson_id", nullable = false, length = 64)
    private String lessonId;

    @Column(nullable = false)
    private int position;

    @Column(name = "question_text", nullable = false)
    private String text;

    @Column(name = "correct_option_position", nullable = false)
    private int correctOptionPosition;

    @ElementCollection
    @CollectionTable(name = "quiz_options", joinColumns = @JoinColumn(name = "question_id"))
    @Column(name = "option_text", nullable = false)
    @OrderColumn(name = "position", nullable = false)
    @ListIndexBase(1)
    private List<String> options = new ArrayList<>();

    protected QuizQuestion() {}

    QuizQuestion(String lessonId, int position, String text, List<String> options, int correctOptionPosition) {
        this.lessonId = lessonId;
        this.position = position;
        this.text = text;
        this.options.addAll(options);
        this.correctOptionPosition = correctOptionPosition;
    }

    public long getId() { return id; }
    public int getPosition() { return position; }
    public String getText() { return text; }
    public List<String> getOptions() { return List.copyOf(options); }
}
