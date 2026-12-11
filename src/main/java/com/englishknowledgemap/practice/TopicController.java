package com.englishknowledgemap.practice;

import com.englishknowledgemap.demo.DemoCatalog;
import com.englishknowledgemap.error.ApiException;
import com.englishknowledgemap.web.CurrentStudent;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/practice/topics")
public class TopicController {

    @GetMapping
    TopicsResponse topics(Principal principal) {
        CurrentStudent.required(principal);
        return new TopicsResponse(DemoCatalog.vocabularyTopics().stream()
                .map(topic -> new Topic(topic.id(), topic.title())).toList());
    }

    @GetMapping("/{vocabularyTopicId}/connections")
    ConnectionsResponse connections(Principal principal, @PathVariable String vocabularyTopicId) {
        CurrentStudent.required(principal);
        DemoCatalog.vocabularyTopic(vocabularyTopicId).orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND, "TOPIC_NOT_FOUND", "Vocabulary topic not found"));
        List<Connection> connections = DemoCatalog.connections(vocabularyTopicId).entrySet().stream()
                .map(entry -> new Connection(entry.getKey().id(), entry.getKey().title(),
                        entry.getKey().description(), entry.getValue()))
                .toList();
        return new ConnectionsResponse(vocabularyTopicId, connections);
    }

    record TopicsResponse(List<Topic> topics) {}
    record Topic(String id, String title) {}
    record ConnectionsResponse(String vocabularyTopicId, List<Connection> connections) {}
    record Connection(String grammarTopicId, String title, String description, int mastery) {}
}
