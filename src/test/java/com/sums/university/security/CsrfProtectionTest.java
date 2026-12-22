package com.sums.university.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CsrfProtectionTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("1. POST with invalid CSRF token is rejected with redirect to /access-denied")
    void testPostWithInvalidCsrfTokenRejected() throws Exception {
        mockMvc.perform(post("/students")
                .with(csrf().useInvalidToken())
                .param("studentCode", "STU-BAD-CSRF")
                .param("firstName", "Test")
                .param("lastName", "BadCsrf")
                .param("email", "badcsrf@agu.edu.kh"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("2. API POST with invalid CSRF returns 403 Forbidden")
    void testApiPostWithInvalidCsrfReturns403() throws Exception {
        mockMvc.perform(post("/students")
                .with(csrf().useInvalidToken())
                .header("Accept", MediaType.APPLICATION_JSON_VALUE)
                .param("studentCode", "STU-API-CSRF")
                .param("firstName", "Api")
                .param("lastName", "Csrf")
                .param("email", "apicsrf@agu.edu.kh"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("3. POST with valid CSRF token is accepted and processed")
    void testPostWithValidCsrfTokenAccepted() throws Exception {
        mockMvc.perform(post("/students")
                .with(csrf())
                .param("studentCode", "STU-CSRF-OK")
                .param("firstName", "Valid")
                .param("lastName", "Csrf")
                .param("email", "validcsrf@agu.edu.kh")
                .param("phone", "012999888"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/students"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("4. POST delete with invalid CSRF token is rejected")
    void testDeleteWithInvalidCsrfTokenRejected() throws Exception {
        mockMvc.perform(post("/students/1/delete")
                .with(csrf().useInvalidToken()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students/1/delete"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("5. Logout POST with invalid CSRF token is rejected")
    void testLogoutWithInvalidCsrfRejected() throws Exception {
        mockMvc.perform(post("/logout")
                .with(csrf().useInvalidToken()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/logout"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("6. POST without CSRF token triggers security redirect")
    void testPostWithoutCsrfTokenTriggersSecurityRedirect() throws Exception {
        mockMvc.perform(post("/students")
                .param("studentCode", "STU-NO-CSRF")
                .param("firstName", "Test")
                .param("lastName", "Csrf")
                .param("email", "nocsrf@agu.edu.kh"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?expired=true"));
    }
}
