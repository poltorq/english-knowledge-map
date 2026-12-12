package com.englishknowledgemap.lesson;

import com.englishknowledgemap.demo.DemoCatalog;
import com.englishknowledgemap.error.ApiException;
import com.englishknowledgemap.practice.PracticeMode;
import com.englishknowledgemap.practice.PracticeSession;
import com.englishknowledgemap.practice.PracticeSessionRepository;
import com.englishknowledgemap.practice.PracticeStatus;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LessonService {
    private final LessonRepository repository;
    private final PracticeSessionRepository sessions;
    private final QuizQuestionRepository quizQuestions;

    public LessonService(LessonRepository repository, PracticeSessionRepository sessions,
            QuizQuestionRepository quizQuestions) {
        this.repository = repository;
        this.sessions = sessions;
        this.quizQuestions = quizQuestions;
    }

    @Transactional(readOnly = true)
    public LessonDtos.ListResponse list(String owner, String sourceValue, String searchValue) {
        List<Lesson> accessible = repository.findAccessible(owner);
        LessonSource source = parseSource(sourceValue);
        String search = searchValue == null ? "" : searchValue.strip().toLowerCase(Locale.ROOT);
        List<Lesson> visible = accessible.stream()
                .filter(lesson -> source == null || lesson.getSource() == source)
                .filter(lesson -> search.isEmpty() || lesson.getTitle().toLowerCase(Locale.ROOT).contains(search))
                .toList();
        Map<String, Progress> sharedProgress = sharedProgress(owner, visible);
        List<LessonDtos.Item> items = visible.stream()
                .map(lesson -> item(lesson, progressFor(lesson, sharedProgress)))
                .toList();
        long teacher = accessible.stream().filter(lesson -> lesson.getSource() == LessonSource.TEACHER).count();
        long personal = accessible.size() - teacher;
        return new LessonDtos.ListResponse(new LessonDtos.Counts(accessible.size(), teacher, personal), items);
    }

    @Transactional(readOnly = true)
    public LessonDtos.Details get(String owner, String id) {
        Lesson lesson = repository.findAccessibleById(id, owner)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "LESSON_NOT_FOUND", "Lesson not found"));
        return details(lesson, owner, progressFor(lesson, sharedProgress(owner, List.of(lesson))),
                quizItems(lesson));
    }

    @Transactional
    public LessonDtos.Details create(String owner, LessonDtos.Create request) {
        String title = requiredTitle(request.title());
        String description = request.description() == null ? "" : request.description().strip();
        Lesson lesson = repository.save(Lesson.personal(UUID.randomUUID().toString(), owner, title, description));
        return details(lesson, owner, Progress.stored(lesson), List.of());
    }

    @Transactional
    public LessonDtos.Details update(String owner, String id, LessonDtos.Update request) {
        Lesson lesson = repository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "LESSON_NOT_FOUND", "Lesson not found"));
        if (lesson.getSource() != LessonSource.PERSONAL || !owner.equals(lesson.getOwnerKey())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "LESSON_NOT_FOUND", "Lesson not found");
        }
        String title = request.title() == null ? null : requiredTitle(request.title());
        String description = request.description() == null ? null : request.description().strip();
        lesson.update(title, description);
        return details(lesson, owner, Progress.stored(lesson), List.of());
    }

    private Map<String, Progress> sharedProgress(String owner, List<Lesson> lessons) {
        List<String> sharedIds = lessons.stream()
                .filter(lesson -> lesson.getSource() == LessonSource.TEACHER)
                .map(Lesson::getId)
                .toList();
        if (sharedIds.isEmpty()) return Map.of();

        return sessions.findByOwnerKeyAndModeAndLessonIdInAndStatusInOrderByCreatedAtDesc(
                        owner, PracticeMode.LESSON, sharedIds,
                        List.of(PracticeStatus.IN_PROGRESS, PracticeStatus.COMPLETED))
                .stream().collect(Collectors.toMap(PracticeSession::getLessonId, Progress::fromSession,
                        (latest, older) -> older.status() == LessonStatus.COMPLETED ? older : latest));
    }

    private static Progress progressFor(Lesson lesson, Map<String, Progress> sharedProgress) {
        return lesson.getSource() == LessonSource.TEACHER
                ? sharedProgress.getOrDefault(lesson.getId(), Progress.NOT_STARTED)
                : Progress.stored(lesson);
    }

    private static String requiredTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_TITLE", "Lesson title is required");
        }
        return title.strip();
    }

    private static LessonSource parseSource(String source) {
        if (source == null || source.isBlank() || "ALL".equalsIgnoreCase(source)) return null;
        try { return LessonSource.valueOf(source.toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_SOURCE", "Unsupported lesson source");
        }
    }

    private static LessonDtos.Item item(Lesson lesson, Progress progress) {
        return new LessonDtos.Item(lesson.getId(), lesson.getTitle(), lesson.getDescription(),
                lesson.getSource(), lesson.getTeacherName(), progress.status(), progress.percent(),
                lesson.getWordsCount(), lesson.getExercisesCount(), lesson.getDueDate(),
                lesson.getUpdatedAt(), lesson.isPracticeAvailable());
    }

    private static LessonDtos.Details details(Lesson lesson, String owner, Progress progress,
            List<LessonDtos.QuizItem> questions) {
        List<LessonDtos.Topic> vocabulary = DemoCatalog.vocabularyTopic(lesson.getVocabularyTopicId())
                .map(topic -> List.of(new LessonDtos.Topic(topic.id(), topic.title()))).orElse(List.of());
        List<LessonDtos.Topic> grammar = DemoCatalog.grammarTopic(lesson.getGrammarTopicId())
                .map(topic -> List.of(new LessonDtos.Topic(topic.id(), topic.title()))).orElse(List.of());
        boolean editable = lesson.getSource() == LessonSource.PERSONAL && owner.equals(lesson.getOwnerKey());
        String author = lesson.getSource() == LessonSource.TEACHER ? lesson.getTeacherName() : "You";
        return new LessonDtos.Details(lesson.getId(), lesson.getTitle(), lesson.getDescription(),
                lesson.getSource(), author, progress.status(), progress.percent(), lesson.getWordsCount(),
                lesson.getExercisesCount(), lesson.getDueDate(), vocabulary, grammar, editable,
                lesson.isPracticeAvailable(), content(lesson), questions);
    }

    private List<LessonDtos.QuizItem> quizItems(Lesson lesson) {
        if (lesson.getCreatedBy() == null || lesson.getSource() != LessonSource.TEACHER) {
            return List.of();
        }
        return quizQuestions.findByLessonIdOrderByPositionAsc(lesson.getId()).stream().map(question -> {
            List<String> options = question.getOptions();
            return new LessonDtos.QuizItem(question.getId(), question.getPosition(), question.getText(),
                    IntStream.range(0, options.size())
                            .mapToObj(i -> new LessonDtos.QuizOption(i + 1, options.get(i)))
                            .toList());
        }).toList();
    }

    private static LessonDtos.LessonContent content(Lesson lesson) {
        if (!DemoCatalog.DEMO_LESSON_ID.equals(lesson.getId())) return null;
        DemoCatalog.LessonContent content = DemoCatalog.demoLessonContent();
        List<LessonDtos.VocabularyEntry> vocabulary = content.vocabulary().stream()
                .map(entry -> new LessonDtos.VocabularyEntry(
                        entry.word(), entry.translation(), entry.example()))
                .toList();
        DemoCatalog.GrammarContent grammar = content.grammar();
        return new LessonDtos.LessonContent(vocabulary,
                new LessonDtos.GrammarContent(grammar.title(), grammar.rules(), grammar.examples()));
    }

    private record Progress(LessonStatus status, int percent) {
        private static final Progress NOT_STARTED = new Progress(LessonStatus.NEW, 0);

        private static Progress stored(Lesson lesson) {
            return new Progress(lesson.getStatus(), lesson.getProgress());
        }

        private static Progress fromSession(PracticeSession session) {
            if (session.getStatus() == PracticeStatus.COMPLETED) {
                return new Progress(LessonStatus.COMPLETED, 100);
            }
            int total = DemoCatalog.exercises(session.getVocabularyTopicId(), session.getGrammarTopicId()).size();
            int answered = Math.min(session.getCurrentPosition() - 1, total);
            int percent = total == 0 ? 0 : (int) Math.round(answered * 100.0 / total);
            return new Progress(LessonStatus.IN_PROGRESS, percent);
        }
    }
}
