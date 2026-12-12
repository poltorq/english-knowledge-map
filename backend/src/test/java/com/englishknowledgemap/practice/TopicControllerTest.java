package com.englishknowledgemap.practice;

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
class TopicControllerTest {
    @Autowired private MockMvc mockMvc;
    private final Principal student = () -> "topics@example.test";

    @Test
    void exposesStableTopicsAndDifferentConnectionMastery() throws Exception {
        mockMvc.perform(get("/api/v1/practice/topics").principal(student))
                .andExpect(status().isOk()).andExpect(jsonPath("$.topics", hasSize(3)));
        assertGivingAdvice("digital-habits", 48);
        assertGivingAdvice("travel-transport", 65);
        assertGivingAdvice("food-cooking", 81);
    }

    @Test
    void rejectsUnknownVocabularyTopic() throws Exception {
        mockMvc.perform(get("/api/v1/practice/topics/missing/connections").principal(student))
                .andExpect(status().isNotFound());
    }

    @Test
    void requiresIdentifiedStudent() throws Exception {
        mockMvc.perform(get("/api/v1/practice/topics")).andExpect(status().isUnauthorized());
    }

    private void assertGivingAdvice(String vocabularyId, int mastery) throws Exception {
        mockMvc.perform(get("/api/v1/practice/topics/{id}/connections", vocabularyId).principal(student))
                .andExpect(status().isOk()).andExpect(jsonPath("$.connections", hasSize(4)))
                .andExpect(jsonPath("$.connections[?(@.grammarTopicId == 'giving-advice')].mastery")
                        .value(mastery));
    }
}
