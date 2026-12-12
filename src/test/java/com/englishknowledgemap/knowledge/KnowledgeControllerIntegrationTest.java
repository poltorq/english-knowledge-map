package com.englishknowledgemap.knowledge;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.security.Principal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class KnowledgeControllerIntegrationTest {
    @Autowired private MockMvc mockMvc;

    private final Principal student = () -> "knowledge-owner@example.test";

    @Test
    void returnsOverviewWithConsistentRecommendedConnection() throws Exception {
        mockMvc.perform(get("/api/v1/knowledge/overview").principal(student))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallMastery").value(74))
                .andExpect(jsonPath("$.dynamics", hasSize(3)))
                .andExpect(jsonPath("$.recommendedReview.vocabularyTopicId").value("digital-habits"))
                .andExpect(jsonPath("$.recommendedReview.grammarTopicId").value("giving-advice"))
                .andExpect(jsonPath("$.recommendedReview.mastery").value(48))
                .andExpect(jsonPath("$.connections[0].mastery").value(48));
    }

    @Test
    void returnsCatalogVocabularyAndGrammarIdentifiers() throws Exception {
        mockMvc.perform(get("/api/v1/knowledge/vocabulary").principal(student))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.topics", hasSize(3)))
                .andExpect(jsonPath("$.topics[0].id").value("digital-habits"));
        mockMvc.perform(get("/api/v1/knowledge/grammar").principal(student))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.topics", hasSize(4)))
                .andExpect(jsonPath("$.topics[0].id").value("giving-advice"));
    }

    @Test
    void requiresIdentifiedStudent() throws Exception {
        mockMvc.perform(get("/api/v1/knowledge/overview")).andExpect(status().isUnauthorized());
    }
}
