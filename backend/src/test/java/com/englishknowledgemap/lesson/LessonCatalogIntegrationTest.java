package com.englishknowledgemap.lesson;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.security.Principal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class LessonCatalogIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private JdbcTemplate jdbc;

    @Test
    void listsFiltersAndSearchesAccessibleLessons() throws Exception {
        mockMvc.perform(get("/api/v1/lessons").principal(student("demo-student@ekm.local")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.counts.all").value(4));
        mockMvc.perform(get("/api/v1/lessons").param("source", "TEACHER")
                        .param("search", " TRAVEL ").principal(student("demo-student@ekm.local")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.counts.teacher").value(3))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].id").value("demo-travel-essentials"));
        mockMvc.perform(get("/api/v1/lessons").param("search", "absent")
                        .principal(student("demo-student@ekm.local")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void returnsDetailsAndHidesOtherStudentsPersonalLessons() throws Exception {
        mockMvc.perform(get("/api/v1/lessons/demo-food-advice")
                        .principal(student("demo-student@ekm.local")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.practiceAvailable").value(true));
        mockMvc.perform(get("/api/v1/lessons/demo-personal-reading")
                        .principal(student("other@example.test")))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/lessons/missing").principal(student("demo-student@ekm.local")))
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void showsTeacherLessonsOnlyAfterPublication() throws Exception {
        String lessonId = "teacher-lesson-draft";
        Principal viewer = student("draft-viewer@example.test");
        jdbc.update("""
                INSERT INTO lessons (id, owner_key, source, status, title, description, progress,
                                     words_count, exercises_count, updated_at, practice_available)
                VALUES (?, ?, 'TEACHER', 'NEW', 'Unpublished quiz', '', 0, 0, 0, CURRENT_TIMESTAMP, FALSE)
                """, lessonId, viewer.getName());

        mockMvc.perform(get("/api/v1/lessons").param("search", "Unpublished quiz").principal(viewer))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items").isEmpty());
        mockMvc.perform(get("/api/v1/lessons/{id}", lessonId).principal(viewer))
                .andExpect(status().isNotFound());

        jdbc.update("UPDATE lessons SET published_at = created_at WHERE id = ?", lessonId);

        mockMvc.perform(get("/api/v1/lessons").param("search", "Unpublished quiz").principal(viewer))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].id").value(lessonId));
        mockMvc.perform(get("/api/v1/lessons/{id}", lessonId).principal(viewer))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(lessonId));
    }

    private static Principal student(String name) { return () -> name; }
}
