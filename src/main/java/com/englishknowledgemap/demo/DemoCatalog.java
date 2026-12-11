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

    private static final Map<String, List<Exercise>> EXERCISES = Map.ofEntries(
            Map.entry(key("digital-habits", "giving-advice"), set("digital-advice",
                    spec("You should ___ your screen time.", List.of("reduce", "reducing", "reduced", "to reduce"), "a",
                            "После should нужна базовая форма глагола.", "Правильно: should reduce — после should используется reduce без to."),
                    spec("You shouldn't ___ your phone during meals.", List.of("checking", "checked", "check", "to check"), "c",
                            "После shouldn't форма глагола не изменяется.", "Правильно: shouldn't check — используется базовая форма check."),
                    spec("You should ___ regular breaks from the screen.", List.of("taking", "take", "took", "to take"), "b",
                            "Вспомни конструкцию should + base form.", "Правильно: should take regular breaks."))),
            Map.entry(key("digital-habits", "present-perfect"), set("digital-perfect",
                    spec("I have ___ my notifications off.", List.of("turn", "turned", "turning", "turns"), "b",
                            "После have нужна третья форма глагола.", "Правильно: have turned — это Present Perfect."),
                    spec("She has never ___ a social media break.", List.of("try", "tried", "trying", "tries"), "b",
                            "После has используется past participle.", "Правильно: has tried a social media break."),
                    spec("They have already ___ the app.", List.of("delete", "deleting", "deleted", "deletes"), "c",
                            "Already часто употребляется с Present Perfect.", "Правильно: have already deleted the app."))),
            Map.entry(key("digital-habits", "past-simple"), set("digital-past",
                    spec("Yesterday, I ___ my phone for two hours.", List.of("switch off", "switched off", "switching off", "switches off"), "b",
                            "Yesterday требует прошедшую форму.", "Правильно: switched off в Past Simple."),
                    spec("She ___ an educational video last night.", List.of("watch", "watched", "watches", "watching"), "b",
                            "Last night указывает на завершенное прошлое.", "Правильно: watched an educational video."),
                    spec("We ___ less time online last weekend.", List.of("spend", "spent", "spending", "spends"), "b",
                            "Нужна прошедшая форма неправильного глагола spend.", "Правильно: spent less time online."))),
            Map.entry(key("digital-habits", "second-conditional"), set("digital-second",
                    spec("If I used my phone less, I ___ better.", List.of("sleep", "slept", "will sleep", "would sleep"), "d",
                            "Во второй части Second Conditional используется would.", "Правильно: would sleep — результат гипотетического условия."),
                    spec("If she turned off notifications, she ___ more focused.", List.of("is", "was", "would be", "will be"), "c",
                            "Это нереальная ситуация в настоящем.", "Правильно: would be more focused."),
                    spec("If we had a digital detox, we ___ more free time.", List.of("have", "had", "will have", "would have"), "d",
                            "Используй would + base form в результате.", "Правильно: would have more free time."))),
            Map.entry(key("travel-transport", "giving-advice"), set("travel-advice",
                    spec("You should ___ your passport before leaving.", List.of("checking", "check", "checked", "to check"), "b",
                            "После should используется начальная форма.", "Правильно: should check your passport."),
                    spec("You shouldn't ___ the last train.", List.of("miss", "missing", "missed", "to miss"), "a",
                            "После shouldn't частица to не нужна.", "Правильно: shouldn't miss the last train."),
                    spec("You should ___ a map with you.", List.of("taking", "took", "take", "to take"), "c",
                            "Нужна базовая форма глагола.", "Правильно: should take a map."))),
            Map.entry(key("travel-transport", "present-perfect"), set("travel-perfect",
                    spec("She has already ___ her flight.", List.of("book", "booked", "booking", "books"), "b",
                            "После has already нужна третья форма.", "Правильно: has already booked her flight."),
                    spec("We have ___ to London twice.", List.of("be", "been", "being", "was"), "b",
                            "Для опыта используется have been.", "Правильно: have been to London twice."),
                    spec("He has just ___ at the station.", List.of("arrive", "arrived", "arriving", "arrives"), "b",
                            "Just в Present Perfect ставится перед participle.", "Правильно: has just arrived."))),
            Map.entry(key("travel-transport", "past-simple"), set("travel-past",
                    spec("We ___ the train yesterday morning.", List.of("catch", "caught", "catching", "catches"), "b",
                            "Yesterday требует Past Simple.", "Правильно: caught the train."),
                    spec("She ___ a taxi to the airport.", List.of("take", "took", "taken", "taking"), "b",
                            "Нужна вторая форма take.", "Правильно: took a taxi."),
                    spec("They ___ in Rome last summer.", List.of("stay", "stayed", "staying", "stays"), "b",
                            "Last summer обозначает завершенное прошлое.", "Правильно: stayed in Rome."))),
            Map.entry(key("travel-transport", "second-conditional"), set("travel-second",
                    spec("If I had more money, I ___ around the world.", List.of("travel", "traveled", "will travel", "would travel"), "d",
                            "Результат Second Conditional начинается с would.", "Правильно: would travel around the world."),
                    spec("If we missed the bus, we ___ a taxi.", List.of("take", "took", "will take", "would take"), "d",
                            "Условие гипотетическое, используй would.", "Правильно: would take a taxi."),
                    spec("If she lived near the station, she ___ there.", List.of("walks", "walked", "will walk", "would walk"), "d",
                            "Во второй части нужна конструкция would + verb.", "Правильно: would walk there."))),
            Map.entry(key("food-cooking", "giving-advice"), List.of(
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
                            "После should используется wash без частицы to."))),
            Map.entry(key("food-cooking", "present-perfect"), set("food-perfect",
                    spec("I have already ___ the vegetables.", List.of("chop", "chopped", "chopping", "chops"), "b",
                            "После have already нужна третья форма.", "Правильно: have already chopped the vegetables."),
                    spec("She has ___ this recipe before.", List.of("try", "tried", "trying", "tries"), "b",
                            "Before здесь описывает жизненный опыт.", "Правильно: has tried this recipe before."),
                    spec("We have just ___ the bread.", List.of("bake", "baked", "baking", "bakes"), "b",
                            "После have just используется past participle.", "Правильно: have just baked the bread."))),
            Map.entry(key("food-cooking", "past-simple"), set("food-past",
                    spec("Yesterday, we ___ dinner together.", List.of("cook", "cooking", "cooked", "cooks"), "c",
                            "Yesterday требует Past Simple.", "Правильно: cooked dinner together."),
                    spec("He ___ the potatoes for ten minutes.", List.of("boil", "boiled", "boiling", "boils"), "b",
                            "Нужна прошедшая форма правильного глагола.", "Правильно: boiled the potatoes."),
                    spec("I ___ some salt to the soup.", List.of("add", "added", "adding", "adds"), "b",
                            "Речь о завершенном действии в прошлом.", "Правильно: added some salt."))),
            Map.entry(key("food-cooking", "second-conditional"), set("food-second",
                    spec("If I had more time, I ___ fresh bread every day.", List.of("bake", "baked", "will bake", "would bake"), "d",
                            "В результате Second Conditional используется would.", "Правильно: would bake fresh bread."),
                    spec("If she knew the recipe, she ___ the meal herself.", List.of("cooks", "cooked", "will cook", "would cook"), "d",
                            "Это гипотетическая ситуация.", "Правильно: would cook the meal."),
                    spec("If we had fresh ingredients, we ___ a healthier dinner.", List.of("make", "made", "will make", "would make"), "d",
                            "После would используется базовая форма.", "Правильно: would make a healthier dinner."))));

    private static final LessonContent DEMO_LESSON_CONTENT = new LessonContent(
            List.of(
                    new VocabularyEntry("cook", "готовить", "I cook dinner every evening."),
                    new VocabularyEntry("bake", "выпекать", "We bake bread at home."),
                    new VocabularyEntry("boil", "варить", "Boil the potatoes for ten minutes."),
                    new VocabularyEntry("chop", "нарезать", "Chop the vegetables carefully."),
                    new VocabularyEntry("add", "добавлять", "Add a little salt."),
                    new VocabularyEntry("ingredients", "ингредиенты", "Prepare all the ingredients."),
                    new VocabularyEntry("recipe", "рецепт", "Follow the recipe."),
                    new VocabularyEntry("fresh", "свежий", "Use fresh vegetables."),
                    new VocabularyEntry("healthy", "полезный", "Choose healthy food."),
                    new VocabularyEntry("meal", "прием пищи", "Breakfast is an important meal.")),
            new GrammarContent(
                    "Giving advice: should / shouldn't",
                    List.of(
                            "should + base form — рекомендация",
                            "shouldn't + base form — совет не делать что-либо",
                            "после should и shouldn't не используется частица to",
                            "форма основного глагола не изменяется"),
                    List.of(
                            "You should eat more vegetables.",
                            "You should follow the recipe.",
                            "You shouldn't add too much sugar.",
                            "You shouldn't skip breakfast.")));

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
        return EXERCISES.getOrDefault(key(vocabularyId, grammarId), List.of());
    }

    public static LessonContent demoLessonContent() {
        return DEMO_LESSON_CONTENT;
    }

    private static String key(String vocabularyId, String grammarId) {
        return vocabularyId + ":" + grammarId;
    }

    private static ExerciseSpec spec(String question, List<String> options, String correctOptionId,
            String hint, String explanation) {
        return new ExerciseSpec(question, options, correctOptionId, hint, explanation);
    }

    private static List<Exercise> set(String idPrefix, ExerciseSpec... specs) {
        return java.util.stream.IntStream.range(0, specs.length)
                .mapToObj(index -> {
                    ExerciseSpec spec = specs[index];
                    return exercise(idPrefix + "-" + (index + 1), index + 1, spec.question(),
                            spec.options(), spec.correctOptionId(), spec.hint(), spec.explanation());
                })
                .toList();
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

    public record VocabularyEntry(String word, String translation, String example) {}

    public record GrammarContent(String title, List<String> rules, List<String> examples) {}

    public record LessonContent(List<VocabularyEntry> vocabulary, GrammarContent grammar) {}

    private record ExerciseSpec(String question, List<String> options, String correctOptionId,
            String hint, String explanation) {}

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
