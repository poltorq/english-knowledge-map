package com.englishknowledgemap.lesson;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import jakarta.validation.constraints.Size;

public final class LessonDtos {
    private LessonDtos() {}

    public record Counts(long all, long teacher, long personal) {}
    public record Topic(String id, String title) {}
    public record Item(
            String id, String title, String description, LessonSource source, String teacherName,
            LessonStatus status, int progress, int wordsCount, int exercisesCount,
            LocalDate dueDate, Instant updatedAt, boolean practiceAvailable) {}
    public record ListResponse(Counts counts, List<Item> items) {}
    public record Details(
            String id, String title, String description, LessonSource source, String author,
            LessonStatus status, int progress, int wordsCount, int exercisesCount,
            LocalDate dueDate, List<Topic> vocabularyTopics, List<Topic> grammarTopics,
            boolean editable, boolean practiceAvailable, LessonContent content, List<QuizItem> questions) {}
    public record QuizItem(long id, int position, String text, List<QuizOption> options) {}
    public record QuizOption(int position, String text) {}
    public record LessonContent(List<VocabularyEntry> vocabulary, GrammarContent grammar) {}
    public record VocabularyEntry(String word, String translation, String example) {}
    public record GrammarContent(String title, List<String> rules, List<String> examples) {}
    public record Create(@Size(max = 120) String title, @Size(max = 500) String description) {}
    public record Update(@Size(max = 120) String title, @Size(max = 500) String description) {}
}
