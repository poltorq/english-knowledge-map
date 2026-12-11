package com.englishknowledgemap.practice;

import java.time.Instant;
import java.util.List;

public final class PracticeDtos {
    private PracticeDtos() {}

    public record CreateSession(
            PracticeMode mode, String lessonId, String vocabularyTopicId, String grammarTopicId) {}
    public record Option(String id, String text) {}
    public record Exercise(
            String id, String type, int position, String question, List<Option> options,
            boolean hintAvailable) {}
    public record Session(
            String sessionId, PracticeMode mode, PracticeStatus status,
            String vocabularyTopicName, String grammarTopicName, int answeredExercises,
            int totalExercises, Exercise currentExercise, CheckedAnswer checkedAnswer) {}
    public record CheckedAnswer(
            String exerciseId, boolean correct, String selectedOptionId, String correctOptionId,
            String correctAnswer, String explanation) {}
    public record Hint(String exerciseId, String hint) {}
    public record SubmitAnswer(String exerciseId, String selectedOptionId) {}
    public record AnswerResult(
            String exerciseId, boolean correct, String selectedOptionId, String correctOptionId,
            String correctAnswer, String explanation, int answeredExercises, int totalExercises,
            Integer nextExercisePosition, boolean allExercisesAnswered) {}
    public record Completion(
            String sessionId, PracticeStatus status, int totalExercises, int correctAnswers,
            int incorrectAnswers, int accuracy, int hintsUsed, Instant completedAt) {}
    public record HistoryItem(
            String id, String title, Instant completedAt, int correctAnswers,
            int totalExercises, int accuracy) {}
    public record History(List<HistoryItem> items) {}
    public record AnswerDetails(
            String exerciseId, String question, String selectedOptionId, String selectedAnswer,
            String correctOptionId, String correctAnswer, boolean correct, String explanation) {}
    public record HistoryDetails(
            String id, String title, Instant completedAt, int totalExercises, int correctAnswers,
            int incorrectAnswers, int accuracy, int hintsUsed, List<AnswerDetails> exercises) {}
}
