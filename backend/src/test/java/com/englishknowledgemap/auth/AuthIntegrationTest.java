package com.englishknowledgemap.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private PasswordEncoder passwordEncoder;

    @Test
    void registersStudentAndAuthenticatesTheNextRequest() throws Exception {
        var registered = mockMvc.perform(authRequest("register", """
                                {"email":"New.Student@Example.test","password":"Student!Password",
                                 "role":"STUDENT"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value("new.student@example.test"))
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn();
        var session = (MockHttpSession) registered.getRequest().getSession(false);
        assertThat(session).isNotNull();

        String hash = jdbc.queryForObject("SELECT password_hash FROM users WHERE email = ?",
                String.class, "new.student@example.test");
        assertThat(hash).isNotEqualTo("Student!Password");
        assertThat(passwordEncoder.matches("Student!Password", hash)).isTrue();
        mockMvc.perform(get("/api/v1/lessons").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/lessons")).andExpect(status().isUnauthorized());
    }

    @Test
    void preventsDuplicateRegistrationAndRejectsMissingCsrfToken() throws Exception {
        String request = """
                {"email":"duplicate@example.test","password":"Student!Password"}
                """;
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isForbidden());
        mockMvc.perform(authRequest("register", request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("STUDENT"));
        mockMvc.perform(authRequest("register", request.replace("duplicate@", "Duplicate@")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("REGISTRATION_FAILED"));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE email = ?",
                Long.class, "duplicate@example.test")).isEqualTo(1L);
    }

    @Test
    void rejectsUnsupportedRegistrationRoles() throws Exception {
        for (String role : new String[] {"\"ADMIN\"", "0", "\"\""}) {
            mockMvc.perform(authRequest("register", """
                            {"email":"invalid-role@example.test","password":"Student!Password","role":%s}
                            """.formatted(role)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void signsInToTheSameAccountFromAnIndependentSession() throws Exception {
        String credentials = """
                {"email":"two.devices@example.test","password":"Student!Password"}
                """;
        var registration = mockMvc.perform(authRequest("register", credentials))
                .andExpect(status().isCreated()).andReturn();
        var first = (MockHttpSession) registration.getRequest().getSession(false);

        var login = mockMvc.perform(authRequest("login", credentials.replace("two.devices@", "TWO.DEVICES@")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("two.devices@example.test"))
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andReturn();
        var second = (MockHttpSession) login.getRequest().getSession(false);
        assertThat(second).isNotNull();
        assertThat(second.getId()).isNotEqualTo(first.getId());

        mockMvc.perform(get("/api/v1/lessons").session(first)).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/lessons").session(second)).andExpect(status().isOk());
    }

    @Test
    void registersTeacherAndUsesTheStoredRoleOnLogin() throws Exception {
        var registered = mockMvc.perform(authRequest("register", """
                        {"email":"teacher-login@example.test","password":"Teacher!Password","role":"TEACHER"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("TEACHER"))
                .andReturn();
        var teacherSession = (MockHttpSession) registered.getRequest().getSession(false);
        var csrfToken = registered.getResponse().getCookie("XSRF-TOKEN");
        assertThat(teacherSession).isNotNull();
        assertThat(csrfToken).isNotNull();
        mockMvc.perform(get("/api/v1/lessons").session(teacherSession)).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/teacher/lessons").session(teacherSession)
                        .cookie(csrfToken).header("X-XSRF-TOKEN", csrfToken.getValue())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"title":"Present Perfect","assignment":{"groupId":9223372036854775807},
                                 "questions":[{"text":"I ___ been there.","options":["have","has"],
                                               "correctOptionPosition":1}]}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RECIPIENT_NOT_FOUND"));

        String valid = """
                {"email":"teacher-login@example.test","password":"Teacher!Password","role":"STUDENT"}
                """;
        for (String invalid : new String[] {
                valid.replace("Teacher!Password", "Incorrect!Password"),
                valid.replace("teacher-login@", "unknown-login@")
        }) {
            var rejected = mockMvc.perform(authRequest("login", invalid))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS")).andReturn();
            assertThat(rejected.getRequest().getSession(false)).isNull();
        }

        var login = mockMvc.perform(authRequest("login", valid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("TEACHER"))
                .andReturn();
        var session = (MockHttpSession) login.getRequest().getSession(false);
        mockMvc.perform(get("/api/v1/lessons").session(session)).andExpect(status().isForbidden());
    }

    private MockHttpServletRequestBuilder authRequest(String endpoint, String body) throws Exception {
        Cookie token = mockMvc.perform(get("/api/hello"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertThat(token).isNotNull();
        return post("/api/v1/auth/" + endpoint)
                .cookie(token).header("X-XSRF-TOKEN", token.getValue())
                .contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
