package com.englishknowledgemap.practice;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.security.Principal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PracticeCompletionIntegrationTest {
    @Autowired private MockMvc mockMvc;

    @Test
    void completesTwoOfThreeIdempotentlyAndAddsDetailedHistory() throws Exception {
        Principal owner = student("completion-owner@example.test");
        String session = create(owner, "CUSTOM");
        answer(owner, session, "food-advice-1", "b");
        answer(owner, session, "food-advice-2", "b");
        answer(owner, session, "food-advice-3", "d");

        for (int attempt = 0; attempt < 2; attempt++) {
            mockMvc.perform(post("/api/v1/practice/sessions/{id}/complete", session).principal(owner))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.correctAnswers").value(2))
                    .andExpect(jsonPath("$.incorrectAnswers").value(1))
                    .andExpect(jsonPath("$.accuracy").value(67));
        }
        mockMvc.perform(get("/api/v1/practice/history").principal(owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items", hasSize(1)));
        mockMvc.perform(get("/api/v1/practice/history/{id}", session).principal(owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.exercises", hasSize(3)))
                .andExpect(jsonPath("$.exercises[1].correct").value(false));
    }

    @Test
    void requiresAllAnswersAndHandlesCancellationState() throws Exception {
        Principal owner = student("cancel-owner@example.test");
        String active = create(owner, "CUSTOM");
        answer(owner, active, "food-advice-1", "b");
        mockMvc.perform(post("/api/v1/practice/sessions/{id}/complete", active).principal(owner))
                .andExpect(status().isConflict());
        for (int attempt = 0; attempt < 2; attempt++) {
            mockMvc.perform(post("/api/v1/practice/sessions/{id}/cancel", active).principal(owner))
                    .andExpect(status().isNoContent());
        }
        mockMvc.perform(get("/api/v1/practice/history").principal(owner))
                .andExpect(jsonPath("$.items").isEmpty());
        mockMvc.perform(get("/api/v1/practice/sessions/{id}", active)
                        .param("position", "1").principal(owner))
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.checkedAnswer.correct").value(true));
        mockMvc.perform(post("/api/v1/practice/sessions/{id}/complete", active).principal(owner))
                .andExpect(status().isConflict());
    }

    @Test
    void completingLessonUpdatesLessonProgress() throws Exception {
        Principal owner = student("lesson-complete@example.test");
        String session = create(owner, "LESSON");
        answer(owner, session, "food-advice-1", "b");
        answer(owner, session, "food-advice-2", "a");
        answer(owner, session, "food-advice-3", "d");
        mockMvc.perform(post("/api/v1/practice/sessions/{id}/complete", session).principal(owner))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/lessons/demo-food-advice").principal(owner))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.progress").value(100));
        mockMvc.perform(post("/api/v1/practice/sessions/{id}/cancel", session).principal(owner))
                .andExpect(status().isConflict());
    }

    private String create(Principal owner, String mode) throws Exception {
        String request = mode.equals("LESSON")
                ? "{\"mode\":\"LESSON\",\"lessonId\":\"demo-food-advice\"}"
                : "{\"mode\":\"CUSTOM\",\"vocabularyTopicId\":\"food-cooking\",\"grammarTopicId\":\"giving-advice\"}";
        String body = mockMvc.perform(post("/api/v1/practice/sessions").principal(owner)
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(body, "$.sessionId");
    }

    private void answer(Principal owner, String session, String exercise, String option) throws Exception {
        mockMvc.perform(post("/api/v1/practice/sessions/{id}/answers", session).principal(owner)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"exerciseId\":\"" + exercise + "\",\"selectedOptionId\":\"" + option + "\"}"))
                .andExpect(status().isOk());
    }

    private static Principal student(String name) { return () -> name; }
}
