package com.englishknowledgemap.profile;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class ProfileIntegrationTest {

    @Autowired private MockMvc mockMvc;

    @Test
    void getsAndPartiallyUpdatesOwnProfile() throws Exception {
        String student = "profile-one@example.test";
        mockMvc.perform(get("/api/v1/profile").with(student(student)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(student))
                .andExpect(jsonPath("$.englishLevel").value("B1"));

        mockMvc.perform(
                        patch("/api/v1/profile")
                                .with(student(student))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"firstName":"Мария","phone":"+79991111111"}
                                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Мария"))
                .andExpect(jsonPath("$.lastName").value(""));
    }

    @Test
    void persistsLearningAndIndependentNotificationSettings() throws Exception {
        String student = "settings@example.test";
        mockMvc.perform(
                        patch("/api/v1/profile/learning")
                                .with(student(student))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"englishLevel":"C1","dailyGoalMinutes":15}
                                        """))
                .andExpect(status().isOk());

        mockMvc.perform(
                        patch("/api/v1/profile/notifications")
                                .with(student(student))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"weeklySummary":false}
                                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notifications.practiceReminder").value(true))
                .andExpect(jsonPath("$.notifications.weeklySummary").value(false));

        mockMvc.perform(get("/api/v1/profile").with(student(student)))
                .andExpect(jsonPath("$.englishLevel").value("C1"))
                .andExpect(jsonPath("$.dailyGoalMinutes").value(15));
    }

    @Test
    void rejectsInvalidSettingsAndProtectedFields() throws Exception {
        mockMvc.perform(
                        patch("/api/v1/profile/learning")
                                .with(student("invalid@example.test"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"englishLevel":"C2","dailyGoalMinutes":7}
                                        """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(
                        patch("/api/v1/profile")
                                .with(student("protected@example.test"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"firstName":"New","email":"attacker@example.test","role":"ADMIN"}
                                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("protected@example.test"));
    }

    @Test
    void isolatesProfilesAndRequiresAuthentication() throws Exception {
        mockMvc.perform(
                        patch("/api/v1/profile")
                                .with(student("alice@example.test"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"firstName":"Alice"}
                                        """))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/profile").with(student("bob@example.test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Student"));
        mockMvc.perform(get("/api/v1/profile")).andExpect(status().isUnauthorized());
    }

    @Test
    void doesNotPretendToDeleteAccountWithoutAuthService() throws Exception {
        mockMvc.perform(delete("/api/v1/profile").with(student("demo-student@ekm.local")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ACCOUNT_DELETION_UNAVAILABLE"));
    }

    private static RequestPostProcessor student(String name) {
        Principal principal = () -> name;
        return request -> {
            request.setUserPrincipal(principal);
            return request;
        };
    }
}
