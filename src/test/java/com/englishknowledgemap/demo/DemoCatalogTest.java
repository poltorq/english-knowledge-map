package com.englishknowledgemap.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import org.junit.jupiter.api.Test;

class DemoCatalogTest {

    @Test
    void containsConsistentUniqueTopicsAndMasteryValues() {
        var vocabulary = DemoCatalog.vocabularyTopics();
        var vocabularyIds = new HashSet<String>();

        assertThat(vocabulary).allMatch(topic -> vocabularyIds.add(topic.id()));
        assertThat(DemoCatalog.grammarTopics())
                .allMatch(topic -> topic.mastery() >= 0 && topic.mastery() <= 100);
        for (var topic : vocabulary) {
            assertThat(DemoCatalog.connections(topic.id()))
                    .hasSize(DemoCatalog.grammarTopics().size())
                    .allSatisfy(
                            (grammar, mastery) ->
                                    assertThat(mastery).isBetween(0, 100));
        }
    }

    @Test
    void containsThreeValidFoodAdviceExercises() {
        var exercises = DemoCatalog.exercises("food-cooking", "giving-advice");

        assertThat(exercises).hasSize(3);
        assertThat(exercises)
                .allSatisfy(
                        exercise -> {
                            assertThat(exercise.options()).hasSize(4);
                            assertThat(exercise.correctOption()).isNotNull();
                        });
    }

    @Test
    void exposesRequiredConnectionValues() {
        assertThat(mastery("digital-habits", "giving-advice")).isEqualTo(48);
        assertThat(mastery("travel-transport", "giving-advice")).isEqualTo(65);
        assertThat(mastery("food-cooking", "giving-advice")).isEqualTo(81);
    }

    private static int mastery(String vocabularyId, String grammarId) {
        return DemoCatalog.connections(vocabularyId).entrySet().stream()
                .filter(entry -> entry.getKey().id().equals(grammarId))
                .findFirst()
                .orElseThrow()
                .getValue();
    }
}
