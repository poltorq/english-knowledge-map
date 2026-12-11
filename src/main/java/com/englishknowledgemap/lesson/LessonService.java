package com.englishknowledgemap.lesson;

import com.englishknowledgemap.demo.DemoCatalog;
import com.englishknowledgemap.error.ApiException;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LessonService {
    private final LessonRepository repository;

    public LessonService(LessonRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public LessonDtos.ListResponse list(String owner, String sourceValue, String searchValue) {
        List<Lesson> accessible = repository.findAccessible(owner);
        LessonSource source = parseSource(sourceValue);
        String search = searchValue == null ? "" : searchValue.strip().toLowerCase(Locale.ROOT);
        List<LessonDtos.Item> items = accessible.stream()
                .filter(lesson -> source == null || lesson.getSource() == source)
                .filter(lesson -> search.isEmpty() || lesson.getTitle().toLowerCase(Locale.ROOT).contains(search))
                .map(LessonService::item)
                .toList();
        long teacher = accessible.stream().filter(lesson -> lesson.getSource() == LessonSource.TEACHER).count();
        long personal = accessible.size() - teacher;
        return new LessonDtos.ListResponse(new LessonDtos.Counts(accessible.size(), teacher, personal), items);
    }

    @Transactional(readOnly = true)
    public LessonDtos.Details get(String owner, String id) {
        Lesson lesson = repository.findAccessibleById(id, owner)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "LESSON_NOT_FOUND", "Lesson not found"));
        return details(lesson, owner);
    }

    @Transactional
    public LessonDtos.Details create(String owner, LessonDtos.Create request) {
        String title = requiredTitle(request.title());
        String description = request.description() == null ? "" : request.description().strip();
        Lesson lesson = repository.save(Lesson.personal(UUID.randomUUID().toString(), owner, title, description));
        return details(lesson, owner);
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
        return details(lesson, owner);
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

    private static LessonDtos.Item item(Lesson lesson) {
        return new LessonDtos.Item(lesson.getId(), lesson.getTitle(), lesson.getDescription(),
                lesson.getSource(), lesson.getTeacherName(), lesson.getStatus(), lesson.getProgress(),
                lesson.getWordsCount(), lesson.getExercisesCount(), lesson.getDueDate(),
                lesson.getUpdatedAt(), lesson.isPracticeAvailable());
    }

    private static LessonDtos.Details details(Lesson lesson, String owner) {
        List<LessonDtos.Topic> vocabulary = DemoCatalog.vocabularyTopic(lesson.getVocabularyTopicId())
                .map(topic -> List.of(new LessonDtos.Topic(topic.id(), topic.title()))).orElse(List.of());
        List<LessonDtos.Topic> grammar = DemoCatalog.grammarTopic(lesson.getGrammarTopicId())
                .map(topic -> List.of(new LessonDtos.Topic(topic.id(), topic.title()))).orElse(List.of());
        boolean editable = lesson.getSource() == LessonSource.PERSONAL && owner.equals(lesson.getOwnerKey());
        String author = lesson.getSource() == LessonSource.TEACHER ? lesson.getTeacherName() : "You";
        return new LessonDtos.Details(lesson.getId(), lesson.getTitle(), lesson.getDescription(),
                lesson.getSource(), author, lesson.getStatus(), lesson.getProgress(), lesson.getWordsCount(),
                lesson.getExercisesCount(), lesson.getDueDate(), vocabulary, grammar, editable,
                lesson.isPracticeAvailable(), content(lesson));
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
}
