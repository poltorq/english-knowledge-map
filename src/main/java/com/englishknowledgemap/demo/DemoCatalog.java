package com.englishknowledgemap.demo;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class DemoCatalog {

    public static final String DEMO_LESSON_ID = "demo-food-advice";
    public static final String DAILY_VOCABULARY_ID = "food-cooking";
    public static final String DAILY_GRAMMAR_ID = "giving-advice";

    private static final List<VocabularyTopic> VOCABULARY =
            List.of(
                    new VocabularyTopic("digital-habits", "Digital habits", 32, 76),
                    new VocabularyTopic("travel-transport", "Travel & transport", 48, 82),
                    new VocabularyTopic("food-cooking", "Food & cooking", 36, 85));

    private static final List<GrammarTopic> GRAMMAR =
            List.of(
                    new GrammarTopic("giving-advice", "Giving advice", "Как давать советы", 65),
                    new GrammarTopic(
                            "present-perfect", "Present Perfect", "Как говорить об опыте", 76),
                    new GrammarTopic("past-simple", "Past Simple", "Как говорить о прошлом", 86),
                    new GrammarTopic(
                            "second-conditional",
                            "Second Conditional",
                            "Как говорить о гипотетических ситуациях",
                            58));

    private static final Map<String, List<Integer>> CONNECTIONS =
            Map.of(
                    "digital-habits", List.of(48, 72, 87, 61),
                    "travel-transport", List.of(65, 86, 78, 54),
                    "food-cooking", List.of(81, 69, 92, 58));

    private static final List<Exercise> FOOD_ADVICE_EXERCISES =
            List.of(
                    exercise(
                            "food-advice-1",
                            1,
                            "You should ___ fresh pasta instead of buying it.",
                            List.of("cooking", "cook", "cooked", "to cook"),
                            "b",
                            "После should используется глагол в начальной форме без to.",
                            "После модального глагола should используется начальная форма глагола: should cook."),
                    exercise(
                            "food-advice-2",
                            2,
                            "You shouldn't ___ too much salt.",
                            List.of("add", "adding", "added", "to add"),
                            "a",
                            "После shouldn't используется то же правило, что и после should.",
                            "После shouldn't используется начальная форма глагола без to: shouldn't add."),
                    exercise(
                            "food-advice-3",
                            3,
                            "You should ___ the vegetables before cooking.",
                            List.of("washed", "washing", "to wash", "wash"),
                            "d",
                            "Выбери начальную форму глагола «мыть».",
                            "После should используется wash без частицы to."));

    private DemoCatalog() {}

    public static List<VocabularyTopic> vocabularyTopics() {
        return VOCABULARY;
    }

    public static List<GrammarTopic> grammarTopics() {
        return GRAMMAR;
    }

    public static Optional<VocabularyTopic> vocabularyTopic(String id) {
        return VOCABULARY.stream().filter(topic -> topic.id().equals(id)).findFirst();
    }

    public static Optional<GrammarTopic> grammarTopic(String id) {
        return GRAMMAR.stream().filter(topic -> topic.id().equals(id)).findFirst();
    }

    public static Map<GrammarTopic, Integer> connections(String vocabularyId) {
        List<Integer> mastery = CONNECTIONS.get(vocabularyId);
        if (mastery == null) {
            return Map.of();
        }
        Map<GrammarTopic, Integer> result = new LinkedHashMap<>();
        for (int index = 0; index < GRAMMAR.size(); index++) {
            result.put(GRAMMAR.get(index), mastery.get(index));
        }
        return Collections.unmodifiableMap(result);
    }

    public static List<Exercise> exercises(String vocabularyId, String grammarId) {
        if (DAILY_VOCABULARY_ID.equals(vocabularyId) && DAILY_GRAMMAR_ID.equals(grammarId)) {
            return FOOD_ADVICE_EXERCISES;
        }
        return List.of();
    }

    private static Exercise exercise(
            String id,
            int position,
            String question,
            List<String> optionTexts,
            String correctOptionId,
            String hint,
            String explanation) {
        List<String> ids = List.of("a", "b", "c", "d");
        List<Option> options =
                java.util.stream.IntStream.range(0, ids.size())
                        .mapToObj(index -> new Option(ids.get(index), optionTexts.get(index)))
                        .toList();
        return new Exercise(
                id, position, question, options, correctOptionId, hint, explanation);
    }

    public record VocabularyTopic(String id, String title, int wordsCount, int mastery) {}

    public record GrammarTopic(String id, String title, String description, int mastery) {}

    public record Option(String id, String text) {}

    public record Exercise(
            String id,
            int position,
            String question,
            List<Option> options,
            String correctOptionId,
            String hint,
            String explanation) {

        public Option correctOption() {
            return options.stream()
                    .filter(option -> option.id().equals(correctOptionId))
                    .findFirst()
                    .orElseThrow();
        }
    }
}
