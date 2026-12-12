package com.englishknowledgemap.lesson;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@EnabledIfEnvironmentVariable(named = "EKM_TEACHER_TEST_DB_URL", matches = ".+")
class TeacherLessonPostgresIntegrationTest {
    private static final String PASSWORD = "Quiz!TestPassword";

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private PasswordEncoder passwords;

    @DynamicPropertySource
    static void postgres(DynamicPropertyRegistry properties) {
        properties.add("spring.datasource.url", () -> System.getenv("EKM_TEACHER_TEST_DB_URL"));
        properties.add("spring.datasource.username", () -> System.getenv("EKM_TEACHER_TEST_DB_USER"));
        properties.add("spring.datasource.password", () -> System.getenv("EKM_TEACHER_TEST_DB_PASSWORD"));
        properties.add("spring.flyway.placeholders.quizCorrectOptionDeferral", () -> "DEFERRABLE INITIALLY DEFERRED");
    }

    @Test
    void publishesQuestionsForGroupMembersAndKeepsTheCorrectOptionsServerSide() throws Exception {
        var group = fixture("group");
        var teacher = login(group.teacher());
        var student = login(group.first());
        var classmate = login(group.second());
        var outsider = login(group.outside());

        String lessonId = publishedId(publish(teacher, "Group quiz", groupAssignment(group.id())));
        mvc.perform(get("/api/v1/lessons").session(student.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].id", hasItem(lessonId)));
        mvc.perform(get("/api/v1/lessons/{id}", lessonId).session(student.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questions.length()").value(2))
                .andExpect(jsonPath("$.questions[0].text").value("I ___ never visited London."))
                .andExpect(jsonPath("$.questions[0].position").value(1))
                .andExpect(jsonPath("$.questions[0].options[0].position").value(1))
                .andExpect(jsonPath("$.questions[0].options[0].text").value("has"))
                .andExpect(jsonPath("$.questions[0].options[1].text").value("have"))
                .andExpect(jsonPath("$.questions[0].correctOptionPosition").doesNotExist())
                .andExpect(jsonPath("$.questions[1].text").value("She ___ already finished."));
        mvc.perform(get("/api/v1/lessons/{id}", lessonId).session(classmate.session()))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/lessons").session(outsider.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].id", not(hasItem(lessonId))));
        mvc.perform(get("/api/v1/lessons/{id}", lessonId).session(outsider.session()))
                .andExpect(status().isNotFound());
        assertThat(jdbc.queryForList("""
                SELECT correct_option_position FROM quiz_questions WHERE lesson_id = ? ORDER BY position
                """, Integer.class, lessonId)).containsExactly(2, 1);
    }

    @Test
    void publishesForOneStudentAndRejectsInvalidOrUnauthorizedPublications() throws Exception {
        var group = fixture("personal");
        var teacher = login(group.teacher());
        var student = login(group.first());
        var classmate = login(group.second());

        String assignment = "{\"studentId\":" + group.first().id() + "}";
        String lessonId = publishedId(publish(teacher, "Individual quiz", assignment));
        mvc.perform(get("/api/v1/lessons/{id}", lessonId).session(student.session()))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/lessons/{id}", lessonId).session(classmate.session()))
                .andExpect(status().isNotFound());

        publish(teacher, "Outside group", "{\"studentId\":" + group.outside().id() + "}")
                .andExpect(status().isNotFound());
        publish(teacher, "Both recipients", "{\"groupId\":" + group.id()
                        + ",\"studentId\":" + group.first().id() + "}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_ASSIGNMENT"));
        publish(student, "Attempted student publish", groupAssignment(group.id()))
                .andExpect(status().isForbidden());
        publishPayload(teacher, payload("Invalid option", assignment).replace("\"correctOptionPosition\": 2",
                        "\"correctOptionPosition\": 3"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_CORRECT_OPTION"));
        assertThat(jdbc.queryForList("SELECT title FROM lessons WHERE created_by = ?", String.class,
                group.teacher().id())).containsExactly("Individual quiz");
    }

    private static String groupAssignment(long groupId) {
        return "{\"groupId\":" + groupId + "}";
    }

    private String publishedId(ResultActions response) throws Exception {
        String body = response.andExpect(status().isCreated())
                .andExpect(jsonPath("$.questionCount").value(2))
                .andExpect(jsonPath("$.publishedAt").exists())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.lessonId");
    }

    private ResultActions publish(Device device, String title, String assignment) throws Exception {
        return publishPayload(device, payload(title, assignment));
    }

    private ResultActions publishPayload(Device device, String body) throws Exception {
        return mvc.perform(post("/api/v1/teacher/lessons").session(device.session())
                .cookie(device.csrf()).header("X-XSRF-TOKEN", device.csrf().getValue())
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String payload(String title, String assignment) {
        return """
                {
                  "title": "%s",
                  "assignment": %s,
                  "questions": [
                    {"text": "I ___ never visited London.", "options": ["has", "have"], "correctOptionPosition": 2},
                    {"text": "She ___ already finished.", "options": ["has", "have"], "correctOptionPosition": 1}
                  ]
                }
                """.formatted(title, assignment);
    }

    private Fixture fixture(String suffix) {
        String hash = passwords.encode(PASSWORD);
        var teacher = account("teacher-" + suffix, "TEACHER", hash);
        var first = account("masha-" + suffix, "STUDENT", hash);
        var second = account("petr-" + suffix, "STUDENT", hash);
        var outside = account("outside-" + suffix, "STUDENT", hash);
        long groupId = jdbc.queryForObject("INSERT INTO study_groups (teacher_id, name) VALUES (?, ?) RETURNING id",
                Long.class, teacher.id(), "English " + suffix);
        jdbc.update("INSERT INTO group_members (group_id, student_id) VALUES (?, ?), (?, ?)",
                groupId, first.id(), groupId, second.id());
        return new Fixture(groupId, teacher, first, second, outside);
    }

    private Account account(String name, String role, String hash) {
        String email = name + "@example.test";
        long id = jdbc.queryForObject("""
                INSERT INTO users (email, password_hash, role) VALUES (?, ?, ?) RETURNING id
                """, Long.class, email, hash, role);
        return new Account(id, email);
    }

    private Device login(Account account) throws Exception {
        Cookie csrf = mvc.perform(get("/api/hello")).andExpect(status().isOk())
                .andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertThat(csrf).isNotNull();
        var result = mvc.perform(post("/api/v1/auth/login")
                        .cookie(csrf).header("X-XSRF-TOKEN", csrf.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(account.email(), PASSWORD)))
                .andExpect(status().isOk()).andReturn();
        Cookie nextToken = result.getResponse().getCookie("XSRF-TOKEN");
        assertThat(nextToken).isNotNull();
        return new Device((MockHttpSession) result.getRequest().getSession(false), nextToken);
    }

    private record Account(long id, String email) {}
    private record Fixture(long id, Account teacher, Account first, Account second, Account outside) {}
    private record Device(MockHttpSession session, Cookie csrf) {}
}
