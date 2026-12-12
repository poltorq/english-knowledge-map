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
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class PracticeSessionIntegrationTest {
    @Autowired private MockMvc mockMvc;

    @Test
    void createsStableSessionWithoutLeakingAnswers() throws Exception {
        Principal owner = student("session-owner@example.test");
        String request = """
                {"mode":"CUSTOM","vocabularyTopicId":"food-cooking","grammarTopicId":"giving-advice"}
                """;
        MvcResult first = mockMvc.perform(post("/api/v1/practice/sessions").principal(owner)
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.totalExercises").value(3))
                .andExpect(jsonPath("$.currentExercise.options", hasSize(4)))
                .andExpect(jsonPath("$.currentExercise.correctOptionId").doesNotExist())
                .andExpect(jsonPath("$.currentExercise.explanation").doesNotExist()).andReturn();
        String id = com.jayway.jsonpath.JsonPath.read(first.getResponse().getContentAsString(), "$.sessionId");

        mockMvc.perform(get("/api/v1/practice/sessions/{id}", id).principal(owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.currentExercise.position").value(1));
        mockMvc.perform(post("/api/v1/practice/sessions").principal(owner)
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(jsonPath("$.sessionId").value(id));
        mockMvc.perform(get("/api/v1/practice/sessions/{id}", id)
                        .principal(student("stranger@example.test")))
                .andExpect(status().isNotFound());
    }

    @Test
    void validatesLessonAndUnknownTopics() throws Exception {
        mockMvc.perform(post("/api/v1/practice/sessions")
                        .principal(student("lesson-session@example.test"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"mode":"LESSON","lessonId":"demo-food-advice"}
                                """))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.mode").value("LESSON"));
        mockMvc.perform(post("/api/v1/practice/sessions")
                        .principal(student("missing@example.test"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"mode":"CUSTOM","vocabularyTopicId":"missing","grammarTopicId":"giving-advice"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void startsDailyAndRecommendedReviewPractice() throws Exception {
        mockMvc.perform(post("/api/v1/practice/sessions")
                        .principal(student("daily@example.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mode\":\"DAILY\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.vocabularyTopicName").value("Food & cooking"));
        mockMvc.perform(post("/api/v1/practice/sessions")
                        .principal(student("review@example.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"mode":"REVIEW","vocabularyTopicId":"digital-habits","grammarTopicId":"giving-advice"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.vocabularyTopicName").value("Digital habits"));
    }

    private static Principal student(String name) { return () -> name; }
}
