package com.englishknowledgemap.lesson;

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
class DemoLessonContentIntegrationTest {
    @Autowired private MockMvc mockMvc;

    @Test
    void returnsCompleteDemoLessonMaterialAndAccurateCounts() throws Exception {
        Principal student = () -> "lesson-content@example.test";
        mockMvc.perform(get("/api/v1/lessons/demo-food-advice").principal(student))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Healthy cooking habits"))
                .andExpect(jsonPath("$.wordsCount").value(10))
                .andExpect(jsonPath("$.exercisesCount").value(3))
                .andExpect(jsonPath("$.content.vocabulary", hasSize(10)))
                .andExpect(jsonPath("$.content.vocabulary[0].word").value("cook"))
                .andExpect(jsonPath("$.content.grammar.rules", hasSize(4)))
                .andExpect(jsonPath("$.content.grammar.examples", hasSize(4)));
    }
}
