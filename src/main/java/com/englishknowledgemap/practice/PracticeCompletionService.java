package com.englishknowledgemap.practice;

import com.englishknowledgemap.demo.DemoCatalog;
import com.englishknowledgemap.error.ApiException;
import com.englishknowledgemap.lesson.LessonRepository;
import com.englishknowledgemap.lesson.LessonSource;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PracticeCompletionService {
    private final PracticeSessionService sessionService;
    private final PracticeSessionRepository sessions;
    private final PracticeAnswerRepository answers;
    private final LessonRepository lessons;

    public PracticeCompletionService(PracticeSessionService sessionService,
            PracticeSessionRepository sessions, PracticeAnswerRepository answers,
            LessonRepository lessons) {
        this.sessionService = sessionService;
        this.sessions = sessions;
        this.answers = answers;
        this.lessons = lessons;
    }

    @Transactional
    public PracticeDtos.Completion complete(String owner, String sessionId) {
        PracticeSession session = sessionService.owned(owner, sessionId);
        if (session.getStatus() == PracticeStatus.CANCELLED) {
            throw conflict("SESSION_CANCELLED", "Cancelled practice cannot be completed");
        }
        List<PracticeAnswer> checked = checkedAnswers(sessionId);
        int total = exercises(session).size();
        if (checked.size() != total) {
            throw conflict("PRACTICE_INCOMPLETE", "All exercises must be answered first");
        }
        session.complete();
        if (session.getLessonId() != null) {
            lessons.findById(session.getLessonId())
                    .filter(lesson -> lesson.getSource() == LessonSource.PERSONAL)
                    .ifPresent(lesson -> lesson.complete());
        }
        return completion(session, checked, total);
    }

    @Transactional
    public void cancel(String owner, String sessionId) {
        PracticeSession session = sessionService.owned(owner, sessionId);
        if (session.getStatus() == PracticeStatus.COMPLETED) {
            throw conflict("SESSION_COMPLETED", "Completed practice cannot be cancelled");
        }
        session.cancel();
    }

    @Transactional(readOnly = true)
    public PracticeDtos.History history(String owner) {
        List<PracticeDtos.HistoryItem> items = sessions
                .findByOwnerKeyAndStatusOrderByCompletedAtDesc(owner, PracticeStatus.COMPLETED).stream()
                .map(this::historyItem).toList();
        return new PracticeDtos.History(items);
    }

    @Transactional(readOnly = true)
    public PracticeDtos.HistoryDetails historyDetails(String owner, String sessionId) {
        PracticeSession session = sessionService.owned(owner, sessionId);
        if (session.getStatus() != PracticeStatus.COMPLETED) {
            throw new ApiException(HttpStatus.NOT_FOUND, "HISTORY_NOT_FOUND", "Completed practice not found");
        }
        List<PracticeAnswer> checked = checkedAnswers(sessionId);
        PracticeDtos.Completion result = completion(session, checked, exercises(session).size());
        List<PracticeDtos.AnswerDetails> details = checked.stream()
                .map(answer -> answerDetails(session, answer)).toList();
        return new PracticeDtos.HistoryDetails(session.getId(), title(session), session.getCompletedAt(),
                result.totalExercises(), result.correctAnswers(), result.incorrectAnswers(),
                result.accuracy(), result.hintsUsed(), details);
    }

    private PracticeDtos.HistoryItem historyItem(PracticeSession session) {
        List<PracticeAnswer> checked = checkedAnswers(session.getId());
        PracticeDtos.Completion result = completion(session, checked, exercises(session).size());
        return new PracticeDtos.HistoryItem(session.getId(), title(session), session.getCompletedAt(),
                result.correctAnswers(), result.totalExercises(), result.accuracy());
    }

    private PracticeDtos.AnswerDetails answerDetails(PracticeSession session, PracticeAnswer answer) {
        DemoCatalog.Exercise exercise = exercises(session).stream()
                .filter(item -> item.id().equals(answer.getExerciseId())).findFirst().orElseThrow();
        String selectedText = exercise.options().stream()
                .filter(option -> option.id().equals(answer.getSelectedOptionId())).findFirst()
                .orElseThrow().text();
        return new PracticeDtos.AnswerDetails(exercise.id(), exercise.question(),
                answer.getSelectedOptionId(), selectedText, exercise.correctOptionId(),
                exercise.correctOption().text(), Boolean.TRUE.equals(answer.getCorrect()),
                exercise.explanation());
    }

    private List<PracticeAnswer> checkedAnswers(String sessionId) {
        return answers.findBySessionIdOrderByAnsweredAtAsc(sessionId).stream()
                .filter(PracticeAnswer::isAnswered).toList();
    }

    private static PracticeDtos.Completion completion(
            PracticeSession session, List<PracticeAnswer> checked, int total) {
        int correct = (int) checked.stream().filter(answer -> Boolean.TRUE.equals(answer.getCorrect())).count();
        int hints = (int) checked.stream().filter(PracticeAnswer::isHintUsed).count();
        int accuracy = total == 0 ? 0 : (int) Math.round(correct * 100.0 / total);
        return new PracticeDtos.Completion(session.getId(), session.getStatus(), total, correct,
                total - correct, accuracy, hints, session.getCompletedAt());
    }

    private static List<DemoCatalog.Exercise> exercises(PracticeSession session) {
        return DemoCatalog.exercises(session.getVocabularyTopicId(), session.getGrammarTopicId());
    }

    private static String title(PracticeSession session) {
        String vocabulary = DemoCatalog.vocabularyTopic(session.getVocabularyTopicId()).orElseThrow().title();
        String grammar = DemoCatalog.grammarTopic(session.getGrammarTopicId()).orElseThrow().title();
        return vocabulary + " + " + grammar;
    }

    private static ApiException conflict(String code, String message) {
        return new ApiException(HttpStatus.CONFLICT, code, message);
    }
}
