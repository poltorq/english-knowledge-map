package com.englishknowledgemap.knowledge;

import com.englishknowledgemap.demo.DemoCatalog;
import com.englishknowledgemap.web.CurrentStudent;
import java.security.Principal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/knowledge")
public class KnowledgeController {

    @GetMapping("/overview")
    Overview overview(Principal principal) {
        CurrentStudent.required(principal);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        Connection recommended = connection("digital-habits", "giving-advice");
        return new Overview(
                74,
                5,
                new VocabularySummary(486, 391),
                new GrammarSummary(25, 18),
                List.of(
                        new DynamicsPoint(today.minusDays(11), 69),
                        new DynamicsPoint(today.minusDays(7), 71),
                        new DynamicsPoint(today, 74)),
                new RecommendedReview(
                        recommended.vocabularyTopicId(),
                        recommended.grammarTopicId(),
                        recommended.vocabularyTopicName() + " + " + recommended.grammarTopicName(),
                        recommended.mastery()),
                List.of(recommended));
    }

    @GetMapping("/vocabulary")
    VocabularyTopics vocabulary(Principal principal) {
        CurrentStudent.required(principal);
        return new VocabularyTopics(DemoCatalog.vocabularyTopics().stream()
                .map(topic -> new VocabularyTopic(
                        topic.id(), topic.title(), topic.wordsCount(), topic.mastery()))
                .toList());
    }

    @GetMapping("/grammar")
    GrammarTopics grammar(Principal principal) {
        CurrentStudent.required(principal);
        return new GrammarTopics(DemoCatalog.grammarTopics().stream()
                .map(topic -> new GrammarTopic(topic.id(), topic.title(), topic.mastery()))
                .toList());
    }

    private static Connection connection(String vocabularyId, String grammarId) {
        DemoCatalog.VocabularyTopic vocabulary =
                DemoCatalog.vocabularyTopic(vocabularyId).orElseThrow();
        DemoCatalog.GrammarTopic grammar = DemoCatalog.grammarTopic(grammarId).orElseThrow();
        int mastery = DemoCatalog.connections(vocabularyId).get(grammar);
        return new Connection(
                vocabulary.id(), grammar.id(), vocabulary.title(), grammar.title(), mastery);
    }

    record Overview(
            int overallMastery,
            int monthlyChange,
            VocabularySummary vocabulary,
            GrammarSummary grammar,
            List<DynamicsPoint> dynamics,
            RecommendedReview recommendedReview,
            List<Connection> connections) {}

    record VocabularySummary(int totalWords, int masteredWords) {}

    record GrammarSummary(int totalTopics, int masteredTopics) {}

    record DynamicsPoint(LocalDate date, int mastery) {}

    record RecommendedReview(
            String vocabularyTopicId,
            String grammarTopicId,
            String title,
            int mastery) {}

    record Connection(
            String vocabularyTopicId,
            String grammarTopicId,
            String vocabularyTopicName,
            String grammarTopicName,
            int mastery) {}

    record VocabularyTopics(List<VocabularyTopic> topics) {}

    record VocabularyTopic(String id, String title, int wordsCount, int mastery) {}

    record GrammarTopics(List<GrammarTopic> topics) {}

    record GrammarTopic(String id, String title, int mastery) {}
}
