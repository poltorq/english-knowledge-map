package com.englishknowledgemap.student;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
class StudentDashboardIntegrationTest {
    @Autowired private MockMvc mockMvc;

    private final Principal student = () -> "dashboard-owner@example.test";

    @Test
    void reflectsProfileAndReturnsExistingCatalogReferences() throws Exception {
        mockMvc.perform(patch("/api/v1/profile")
                        .principal(student)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Мария\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/student/dashboard").principal(student))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("Мария"))
                .andExpect(jsonPath("$.dailyPractice.vocabularyTopicId").value("food-cooking"))
                .andExpect(jsonPath("$.dailyPractice.grammarTopicId").value("giving-advice"))
                .andExpect(jsonPath("$.recommendedReview.mastery").value(48))
                .andExpect(jsonPath("$.recentLessons[*].id", hasItem("demo-food-advice")));
    }

    @Test
    void excludesOtherStudentsPersonalLessons() throws Exception {
        Principal other = () -> "other-dashboard-owner@example.test";
        String body = mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/api/v1/lessons")
                        .principal(other)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Private other lesson\"}"))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String lessonId = com.jayway.jsonpath.JsonPath.read(body, "$.id");

        mockMvc.perform(get("/api/v1/student/dashboard").principal(student))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recentLessons[*].id", org.hamcrest.Matchers.not(hasItem(lessonId))));
    }
}
