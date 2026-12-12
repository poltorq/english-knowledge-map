package com.englishknowledgemap.lesson;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
class PersonalLessonIntegrationTest {
    @Autowired private MockMvc mockMvc;

    @Test
    void createsListsGetsAndPartiallyUpdatesPersonalLesson() throws Exception {
        Principal owner = student("lesson-owner@example.test");
        MvcResult created = mockMvc.perform(post("/api/v1/lessons").principal(owner)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":" My English lesson ","description":"Initial"}
                                """))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.source").value("PERSONAL"))
                .andExpect(jsonPath("$.practiceAvailable").value(false)).andReturn();
        String id = com.jayway.jsonpath.JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/v1/lessons").param("source", "PERSONAL").principal(owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[*].id", hasItem(id)));
        mockMvc.perform(patch("/api/v1/lessons/{id}", id).principal(owner)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"title":"Updated title"}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Updated title"))
                .andExpect(jsonPath("$.description").value("Initial"));
        mockMvc.perform(get("/api/v1/lessons/{id}", id).principal(owner))
                .andExpect(jsonPath("$.title").value("Updated title"));
    }

    @Test
    void rejectsBlankTitleAndEditingUnavailableLessons() throws Exception {
        mockMvc.perform(post("/api/v1/lessons").principal(student("x@example.test"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"title":"   "}
                                """))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/v1/lessons/demo-food-advice")
                        .principal(student("x@example.test")).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Cannot edit"}
                                """))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/v1/lessons/demo-personal-reading")
                        .principal(student("other@example.test")).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Cannot edit"}
                                """))
                .andExpect(status().isNotFound());
    }

    private static Principal student(String name) { return () -> name; }
}
