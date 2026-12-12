package com.englishknowledgemap.practice;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.englishknowledgemap.demo.DemoCatalog;
import java.security.Principal;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class AllTopicCombinationsIntegrationTest {
    @Autowired private MockMvc mockMvc;

    @Test
    void startsEveryTopicCombinationWithThreeValidExercises() throws Exception {
        Principal owner = () -> "all-combinations@example.test";
        var exerciseIds = new HashSet<String>();
        for (var vocabulary : DemoCatalog.vocabularyTopics()) {
            for (var grammar : DemoCatalog.grammarTopics()) {
                var exercises = DemoCatalog.exercises(vocabulary.id(), grammar.id());
                org.junit.jupiter.api.Assertions.assertEquals(3, exercises.size());
                for (var exercise : exercises) {
                    org.junit.jupiter.api.Assertions.assertTrue(exerciseIds.add(exercise.id()));
                    org.junit.jupiter.api.Assertions.assertEquals(4, exercise.options().size());
                    org.junit.jupiter.api.Assertions.assertEquals(
                            4, exercise.options().stream().map(DemoCatalog.Option::text).distinct().count());
                }
                String body = mockMvc.perform(post("/api/v1/practice/sessions")
                                .principal(owner)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"mode\":\"CUSTOM\",\"vocabularyTopicId\":\""
                                        + vocabulary.id() + "\",\"grammarTopicId\":\""
                                        + grammar.id() + "\"}"))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.totalExercises").value(3))
                        .andExpect(jsonPath("$.currentExercise.options", hasSize(4)))
                        .andExpect(jsonPath("$.currentExercise.correctOptionId").doesNotExist())
                        .andReturn().getResponse().getContentAsString();
                String sessionId = com.jayway.jsonpath.JsonPath.read(body, "$.sessionId");
                for (var exercise : exercises) {
                    mockMvc.perform(post("/api/v1/practice/sessions/{id}/answers", sessionId)
                                    .principal(owner)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("{\"exerciseId\":\"" + exercise.id()
                                            + "\",\"selectedOptionId\":\""
                                            + exercise.correctOptionId() + "\"}"))
                            .andExpect(status().isOk())
                            .andExpect(jsonPath("$.correct").value(true));
                }
                mockMvc.perform(post("/api/v1/practice/sessions/{id}/complete", sessionId)
                                .principal(owner))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.accuracy").value(100));
            }
        }
        org.junit.jupiter.api.Assertions.assertEquals(36, exerciseIds.size());
    }
}
