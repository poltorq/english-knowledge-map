package com.englishknowledgemap.practice;

import com.englishknowledgemap.demo.DemoCatalog;
import com.englishknowledgemap.error.ApiException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PracticeAnswerService {
    private final PracticeSessionService sessionService;
    private final PracticeAnswerRepository answers;

    public PracticeAnswerService(PracticeSessionService sessionService, PracticeAnswerRepository answers) {
        this.sessionService = sessionService;
        this.answers = answers;
    }

    @Transactional
    public PracticeDtos.Hint hint(String owner, String sessionId, String exerciseId) {
        PracticeSession session = active(owner, sessionId);
        DemoCatalog.Exercise exercise = exerciseInSession(session, exerciseId);
        if (exercise.position() > session.getCurrentPosition()) {
            throw unavailable();
        }
        PracticeAnswer answer = answers.findBySessionIdAndExerciseId(sessionId, exerciseId)
                .orElseGet(() -> PracticeAnswer.forExercise(sessionId, exerciseId));
        answer.markHintUsed();
        answers.save(answer);
        return new PracticeDtos.Hint(exerciseId, exercise.hint());
    }

    @Transactional
    public PracticeDtos.AnswerResult answer(
            String owner, String sessionId, PracticeDtos.SubmitAnswer request) {
        if (request.exerciseId() == null || request.selectedOptionId() == null) {
            throw bad("ANSWER_REQUIRED", "Exercise and selected option are required");
        }
        PracticeSession session = active(owner, sessionId);
        DemoCatalog.Exercise exercise = exerciseInSession(session, request.exerciseId());
        DemoCatalog.Option selected = exercise.options().stream()
                .filter(option -> option.id().equals(request.selectedOptionId())).findFirst()
                .orElseThrow(() -> bad("OPTION_NOT_FOUND", "Selected option does not exist"));
        PracticeAnswer answer = answers.findBySessionIdAndExerciseId(sessionId, exercise.id())
                .orElseGet(() -> PracticeAnswer.forExercise(sessionId, exercise.id()));
        if (answer.isAnswered()) {
            if (!answer.getSelectedOptionId().equals(request.selectedOptionId())) {
                throw new ApiException(HttpStatus.CONFLICT, "ANSWER_ALREADY_CHECKED", "Answer cannot be changed");
            }
            return result(session, exercise, answer);
        }
        if (exercise.position() != session.getCurrentPosition()) {
            throw unavailable();
        }
        boolean correct = selected.id().equals(exercise.correctOptionId());
        answer.check(selected.id(), correct);
        answers.save(answer);
        List<DemoCatalog.Exercise> exercises = exercises(session);
        session.advanceAfterAnswer(exercises.size());
        return result(session, exercise, answer);
    }

    private PracticeSession active(String owner, String sessionId) {
        PracticeSession session = sessionService.owned(owner, sessionId);
        if (session.getStatus() != PracticeStatus.IN_PROGRESS) {
            throw new ApiException(HttpStatus.CONFLICT, "SESSION_NOT_ACTIVE", "Practice session is not active");
        }
        return session;
    }

    private static DemoCatalog.Exercise exerciseInSession(PracticeSession session, String exerciseId) {
        List<DemoCatalog.Exercise> exercises = exercises(session);
        return exercises.stream().filter(item -> item.id().equals(exerciseId))
                .findFirst().orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "EXERCISE_NOT_FOUND", "Exercise not found"));
    }

    private PracticeDtos.AnswerResult result(
            PracticeSession session, DemoCatalog.Exercise exercise, PracticeAnswer answer) {
        int answered = (int) answers.countBySessionIdAndAnsweredAtIsNotNull(session.getId());
        int total = exercises(session).size();
        boolean allAnswered = answered == total;
        return new PracticeDtos.AnswerResult(exercise.id(), Boolean.TRUE.equals(answer.getCorrect()),
                answer.getSelectedOptionId(), exercise.correctOptionId(), exercise.correctOption().text(),
                exercise.explanation(), answered, total, allAnswered ? null : session.getCurrentPosition(),
                allAnswered);
    }

    private static List<DemoCatalog.Exercise> exercises(PracticeSession session) {
        return DemoCatalog.exercises(session.getVocabularyTopicId(), session.getGrammarTopicId());
    }

    private static ApiException bad(String code, String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, code, message);
    }

    private static ApiException unavailable() {
        return new ApiException(
                HttpStatus.CONFLICT, "EXERCISE_NOT_AVAILABLE", "Exercise is not currently available");
    }
}
