package com.englishknowledgemap.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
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

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private PasswordEncoder passwordEncoder;

    @Test
    void registersStudentAndAuthenticatesTheNextRequest() throws Exception {
        Cookie token = mockMvc.perform(get("/api/hello"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertThat(token).isNotNull();

        var registered = mockMvc.perform(post("/api/v1/auth/register")
                        .cookie(token).header("X-XSRF-TOKEN", token.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"New.Student@Example.test","password":"Student!Password",
                                 "role":"TEACHER"}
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
        mockMvc.perform(post("/api/v1/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request.replace("duplicate@", "Duplicate@")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("REGISTRATION_FAILED"));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE email = ?",
                Long.class, "duplicate@example.test")).isEqualTo(1L);
    }
}
