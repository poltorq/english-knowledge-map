package com.englishknowledgemap.practice;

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
            int totalExercises, Exercise currentExercise) {}
    public record Hint(String exerciseId, String hint) {}
    public record SubmitAnswer(String exerciseId, String selectedOptionId) {}
    public record AnswerResult(
            String exerciseId, boolean correct, String selectedOptionId, String correctOptionId,
            String correctAnswer, String explanation, int answeredExercises, int totalExercises,
            Integer nextExercisePosition, boolean allExercisesAnswered) {}
}
