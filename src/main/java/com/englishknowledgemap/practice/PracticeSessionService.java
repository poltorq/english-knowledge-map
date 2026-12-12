package com.englishknowledgemap.practice;

import com.englishknowledgemap.demo.DemoCatalog;
import com.englishknowledgemap.error.ApiException;
import com.englishknowledgemap.lesson.Lesson;
import com.englishknowledgemap.lesson.LessonRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PracticeSessionService {
    private final PracticeSessionRepository sessions;
    private final LessonRepository lessons;
    private final PracticeAnswerRepository answers;

    public PracticeSessionService(PracticeSessionRepository sessions, LessonRepository lessons,
            PracticeAnswerRepository answers) {
        this.sessions = sessions;
        this.lessons = lessons;
        this.answers = answers;
    }

    @Transactional
    public PracticeDtos.Session create(String owner, PracticeDtos.CreateSession request) {
        if (request.mode() == null) {
            throw bad("INVALID_MODE", "Practice mode is required");
        }
        Selection selection = select(owner, request);
        ensureExercises(selection.vocabularyId(), selection.grammarId());
        PracticeSession session = sessions
                .findFirstByOwnerKeyAndModeAndStatusAndVocabularyTopicIdAndGrammarTopicIdAndLessonIdOrderByCreatedAtDesc(
                        owner, request.mode(), PracticeStatus.IN_PROGRESS, selection.vocabularyId(),
                        selection.grammarId(), selection.lessonId())
                .orElseGet(() -> sessions.save(PracticeSession.start(UUID.randomUUID().toString(), owner,
                        request.mode(), selection.vocabularyId(), selection.grammarId(), selection.lessonId())));
        int answered = (int) answers.countBySessionIdAndAnsweredAtIsNotNull(session.getId());
        return response(session, answered, Math.min(session.getCurrentPosition(), 3));
    }

    @Transactional(readOnly = true)
    public PracticeDtos.Session get(String owner, String sessionId, Integer position) {
        PracticeSession session = owned(owner, sessionId);
        int requested = position == null ? Math.min(session.getCurrentPosition(), 3) : position;
        if (requested > session.getCurrentPosition() || requested < 1) {
            throw new ApiException(HttpStatus.CONFLICT, "EXERCISE_NOT_AVAILABLE", "Exercise is not available yet");
        }
        return response(session, (int) answers.countBySessionIdAndAnsweredAtIsNotNull(sessionId), requested);
    }

    public PracticeSession owned(String owner, String id) {
        return sessions.findByIdAndOwnerKey(id, owner)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "SESSION_NOT_FOUND", "Practice session not found"));
    }

    private Selection select(String owner, PracticeDtos.CreateSession request) {
        if (request.mode() == PracticeMode.LESSON) {
            if (request.lessonId() == null) throw bad("LESSON_REQUIRED", "Lesson is required");
            Lesson lesson = lessons.findAccessibleById(request.lessonId(), owner)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "LESSON_NOT_FOUND", "Lesson not found"));
            if (!lesson.isPracticeAvailable()) throw bad("PRACTICE_UNAVAILABLE", "Lesson practice is unavailable");
            return new Selection(lesson.getVocabularyTopicId(), lesson.getGrammarTopicId(), lesson.getId());
        }
        if (request.mode() == PracticeMode.DAILY) {
            return new Selection(DemoCatalog.DAILY_VOCABULARY_ID, DemoCatalog.DAILY_GRAMMAR_ID, null);
        }
        if (request.vocabularyTopicId() == null || request.grammarTopicId() == null) {
            throw bad("TOPICS_REQUIRED", "Vocabulary and grammar topics are required");
        }
        DemoCatalog.vocabularyTopic(request.vocabularyTopicId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "TOPIC_NOT_FOUND", "Vocabulary topic not found"));
        DemoCatalog.grammarTopic(request.grammarTopicId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "TOPIC_NOT_FOUND", "Grammar topic not found"));
        return new Selection(request.vocabularyTopicId(), request.grammarTopicId(), null);
    }

    private static void ensureExercises(String vocabularyId, String grammarId) {
        if (DemoCatalog.exercises(vocabularyId, grammarId).isEmpty()) {
            throw bad("PRACTICE_UNAVAILABLE", "Practice is unavailable for this topic combination");
        }
    }

    private PracticeDtos.Session response(PracticeSession session, int answered, int position) {
        var vocabulary = DemoCatalog.vocabularyTopic(session.getVocabularyTopicId()).orElseThrow();
        var grammar = DemoCatalog.grammarTopic(session.getGrammarTopicId()).orElseThrow();
        List<DemoCatalog.Exercise> exercises = DemoCatalog.exercises(vocabulary.id(), grammar.id());
        DemoCatalog.Exercise exercise = exercises.get(position - 1);
        List<PracticeDtos.Option> options = exercise.options().stream()
                .map(option -> new PracticeDtos.Option(option.id(), option.text())).toList();
        PracticeDtos.CheckedAnswer checkedAnswer = answers
                .findBySessionIdAndExerciseId(session.getId(), exercise.id())
                .filter(PracticeAnswer::isAnswered)
                .map(answer -> new PracticeDtos.CheckedAnswer(
                        exercise.id(), Boolean.TRUE.equals(answer.getCorrect()),
                        answer.getSelectedOptionId(), exercise.correctOptionId(),
                        exercise.correctOption().text(), exercise.explanation()))
                .orElse(null);
        return new PracticeDtos.Session(session.getId(), session.getMode(), session.getStatus(),
                vocabulary.title(), grammar.title(), answered, exercises.size(),
                new PracticeDtos.Exercise(exercise.id(), "MULTIPLE_CHOICE", exercise.position(),
                        exercise.question(), options, true), checkedAnswer);
    }

    private static ApiException bad(String code, String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, code, message);
    }

    private record Selection(String vocabularyId, String grammarId, String lessonId) {}
}
