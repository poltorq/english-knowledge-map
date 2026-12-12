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
class DemoPracticeHistoryIntegrationTest {
    @Autowired private MockMvc mockMvc;

    private final Principal demoStudent = () -> "demo-student@ekm.local";

    @Test
    void returnsThreeConsistentDemoResultsWithAnswerDetails() throws Exception {
        mockMvc.perform(get("/api/v1/practice/history").principal(demoStudent))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(3)))
                .andExpect(jsonPath("$.items[0].id").value("demo-history-food-advice"))
                .andExpect(jsonPath("$.items[0].accuracy").value(100))
                .andExpect(jsonPath("$.items[1].accuracy").value(67))
                .andExpect(jsonPath("$.items[2].accuracy").value(33));

        mockMvc.perform(get("/api/v1/practice/history/demo-history-travel-perfect")
                        .principal(demoStudent))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correctAnswers").value(2))
                .andExpect(jsonPath("$.incorrectAnswers").value(1))
                .andExpect(jsonPath("$.hintsUsed").value(1))
                .andExpect(jsonPath("$.exercises", hasSize(3)))
                .andExpect(jsonPath("$.exercises[1].correct").value(false))
                .andExpect(jsonPath("$.exercises[1].selectedAnswer").value("be"))
                .andExpect(jsonPath("$.exercises[1].correctAnswer").value("been"))
                .andExpect(jsonPath("$.exercises[1].explanation").isNotEmpty());
    }

    @Test
    void hidesDemoHistoryFromOtherStudents() throws Exception {
        mockMvc.perform(get("/api/v1/practice/history/demo-history-food-advice")
                        .principal(() -> "other-history@example.test"))
                .andExpect(status().isNotFound());
    }
}
