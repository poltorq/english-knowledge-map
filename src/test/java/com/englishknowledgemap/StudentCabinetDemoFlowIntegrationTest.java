package com.englishknowledgemap;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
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
class StudentCabinetDemoFlowIntegrationTest {
    @Autowired private MockMvc mockMvc;

    private final Principal student = () -> "full-demo-owner@example.test";

    @Test
    void completesStudentCabinetApiFlow() throws Exception {
        mockMvc.perform(get("/api/v1/student/dashboard").principal(student))
                .andExpect(status().isOk());

        String lessonBody = mockMvc.perform(post("/api/v1/lessons")
                        .principal(student)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"My demo lesson\",\"description\":\"Initial\"}"))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String personalLessonId = JsonPath.read(lessonBody, "$.id");
        mockMvc.perform(patch("/api/v1/lessons/{id}", personalLessonId)
                        .principal(student)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated demo lesson\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated demo lesson"));
        mockMvc.perform(get("/api/v1/lessons?source=PERSONAL&search=updated").principal(student))
                .andExpect(jsonPath("$.items[*].id", hasItem(personalLessonId)));

        assertConnection("digital-habits", 48);
        assertConnection("travel-transport", 65);
        assertConnection("food-cooking", 81);

        String session = createPractice();
        mockMvc.perform(post("/api/v1/practice/sessions/{session}/exercises/food-advice-1/hint", session)
                        .principal(student))
                .andExpect(status().isOk());
        answer(session, "food-advice-1", "b", true);
        answer(session, "food-advice-2", "b", false);
        answer(session, "food-advice-3", "d", true);
        mockMvc.perform(post("/api/v1/practice/sessions/{session}/complete", session).principal(student))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correctAnswers").value(2))
                .andExpect(jsonPath("$.accuracy").value(67))
                .andExpect(jsonPath("$.hintsUsed").value(1));
        mockMvc.perform(get("/api/v1/practice/history/{session}", session).principal(student))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exercises[1].correct").value(false));

        mockMvc.perform(patch("/api/v1/profile")
                        .principal(student)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Екатерина\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/v1/profile/learning")
                        .principal(student)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"englishLevel\":\"C1\",\"dailyGoalMinutes\":20}"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/v1/profile/notifications")
                        .principal(student)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"weeklySummary\":false}"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/profile").principal(student))
                .andExpect(jsonPath("$.firstName").value("Екатерина"))
                .andExpect(jsonPath("$.englishLevel").value("C1"))
                .andExpect(jsonPath("$.dailyGoalMinutes").value(20))
                .andExpect(jsonPath("$.notifications.weeklySummary").value(false));
        mockMvc.perform(get("/api/v1/student/dashboard").principal(student))
                .andExpect(jsonPath("$.studentName").value("Екатерина"));
    }

    private void assertConnection(String vocabularyId, int mastery) throws Exception {
        mockMvc.perform(get("/api/v1/practice/topics/{id}/connections", vocabularyId).principal(student))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.connections[0].grammarTopicId").value("giving-advice"))
                .andExpect(jsonPath("$.connections[0].mastery").value(mastery));
    }

    private String createPractice() throws Exception {
        String body = mockMvc.perform(post("/api/v1/practice/sessions")
                        .principal(student)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mode\":\"CUSTOM\",\"vocabularyTopicId\":\"food-cooking\","
                                + "\"grammarTopicId\":\"giving-advice\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.currentExercise.options.length()").value(4))
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(body, "$.sessionId");
    }

    private void answer(String session, String exercise, String option, boolean correct) throws Exception {
        mockMvc.perform(post("/api/v1/practice/sessions/{session}/answers", session)
                        .principal(student)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"exerciseId\":\"" + exercise + "\",\"selectedOptionId\":\""
                                + option + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(correct));
    }
}
