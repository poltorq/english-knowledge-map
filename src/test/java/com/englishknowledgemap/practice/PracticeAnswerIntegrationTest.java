package com.englishknowledgemap.practice;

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
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class PracticeAnswerIntegrationTest {
    @Autowired private MockMvc mockMvc;

    @Test
    void recordsHintAndCorrectAnswerIdempotentlyWithoutEarlyLeak() throws Exception {
        Principal owner = student("answer-owner@example.test");
        String session = createSession(owner);
        mockMvc.perform(get("/api/v1/practice/sessions/{id}", session).principal(owner))
                .andExpect(jsonPath("$.currentExercise.correctOptionId").doesNotExist());

        for (int attempt = 0; attempt < 2; attempt++) {
            mockMvc.perform(post("/api/v1/practice/sessions/{id}/exercises/food-advice-1/hint", session)
                            .principal(owner))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.exerciseId").value("food-advice-1"));
        }
        String answer = """
                {"exerciseId":"food-advice-1","selectedOptionId":"b"}
                """;
        for (int attempt = 0; attempt < 2; attempt++) {
            mockMvc.perform(post("/api/v1/practice/sessions/{id}/answers", session).principal(owner)
                            .contentType(MediaType.APPLICATION_JSON).content(answer))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.correct").value(true))
                    .andExpect(jsonPath("$.answeredExercises").value(1))
                    .andExpect(jsonPath("$.nextExercisePosition").value(2));
        }
        mockMvc.perform(get("/api/v1/practice/sessions/{id}", session)
                        .param("position", "1").principal(owner))
                .andExpect(jsonPath("$.checkedAnswer.correct").value(true))
                .andExpect(jsonPath("$.checkedAnswer.correctOptionId").value("b"))
                .andExpect(jsonPath("$.checkedAnswer.explanation").isNotEmpty());
        mockMvc.perform(post("/api/v1/practice/sessions/{id}/answers", session).principal(owner)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"exerciseId":"food-advice-1","selectedOptionId":"a"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsSkippingUnknownOptionsAndOtherSessionsExercises() throws Exception {
        Principal owner = student("sequence-owner@example.test");
        String session = createSession(owner);
        mockMvc.perform(post("/api/v1/practice/sessions/{id}/answers", session).principal(owner)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"exerciseId":"food-advice-2","selectedOptionId":"a"}
                                """))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/api/v1/practice/sessions/{id}/answers", session).principal(owner)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"exerciseId":"food-advice-1","selectedOptionId":"z"}
                                """))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/practice/sessions/{id}/answers", session)
                        .principal(student("stranger@example.test")).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"exerciseId":"food-advice-1","selectedOptionId":"b"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsWrongAnswerAsSuccessfulLearningResult() throws Exception {
        Principal owner = student("wrong-owner@example.test");
        String session = createSession(owner);
        mockMvc.perform(post("/api/v1/practice/sessions/{id}/answers", session).principal(owner)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"exerciseId":"food-advice-1","selectedOptionId":"a"}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.correct").value(false))
                .andExpect(jsonPath("$.correctOptionId").value("b"))
                .andExpect(jsonPath("$.explanation").isNotEmpty());
    }

    private String createSession(Principal owner) throws Exception {
        String body = mockMvc.perform(post("/api/v1/practice/sessions").principal(owner)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"mode":"CUSTOM","vocabularyTopicId":"food-cooking","grammarTopicId":"giving-advice"}
                                """))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(body, "$.sessionId");
    }

    private static Principal student(String name) { return () -> name; }
}
