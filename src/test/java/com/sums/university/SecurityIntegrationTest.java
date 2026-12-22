package com.sums.university;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class SecurityIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc getSecureMockMvc() {
        return MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @DisplayName("1. Unauthenticated request to /admin/dashboard redirects to /login")
    void testUnauthenticatedAdminAccessRedirectsToLogin() throws Exception {
        getSecureMockMvc().perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("2. Unauthenticated request to /dashboard redirects to /login")
    void testUnauthenticatedDashboardAccessRedirectsToLogin() throws Exception {
        getSecureMockMvc().perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("3. Public auth endpoints /login and /register return HTTP 200 OK")
    void testPublicAuthEndpointsPermitted() throws Exception {
        getSecureMockMvc().perform(get("/login"))
                .andExpect(status().isOk());

        getSecureMockMvc().perform(get("/register"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "student_user", roles = {"STUDENT"})
    @DisplayName("4. Authenticated STUDENT attempting /admin/dashboard is blocked with redirect to /access-denied")
    void testStudentForbiddenFromAdminSection() throws Exception {
        getSecureMockMvc().perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/dashboard"));
    }

    @Test
    @WithMockUser(username = "admin_user", roles = {"ADMIN"})
    @DisplayName("5. Authenticated ADMIN accessing /admin/dashboard returns HTTP 200 OK")
    void testAdminAuthorizedForAdminDashboard() throws Exception {
        getSecureMockMvc().perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"));
    }

    @Test
    @WithMockUser(username = "lecturer_user", roles = {"LECTURER"})
    @DisplayName("6. Authenticated LECTURER accessing /lecturer/dashboard returns HTTP 200 OK")
    void testLecturerAuthorizedForLecturerDashboard() throws Exception {
        getSecureMockMvc().perform(get("/lecturer/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("lecturer/dashboard"));
    }

    @Test
    @DisplayName("7. POST to /register with invalid CSRF token is intercepted and redirected to /access-denied")
    void testPostWithInvalidCsrfRejected() throws Exception {
        getSecureMockMvc().perform(post("/register")
                        .with(csrf().useInvalidToken())
                        .param("username", "csrfattack")
                        .param("email", "attack@example.com")
                        .param("password", "Pass12345!")
                        .param("confirmPassword", "Pass12345!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/register"));
    }

    @Test
    @DisplayName("8. POST to /register with valid CSRF token is processed and redirects to /registration-success")
    void testPostWithCsrfProcessed() throws Exception {
        getSecureMockMvc().perform(post("/register")
                        .with(csrf())
                        .param("firstName", "Legit")
                        .param("lastName", "Student")
                        .param("username", "legitstudent")
                        .param("email", "legit@sums.edu.kh")
                        .param("password", "SecurePass12345!")
                        .param("confirmPassword", "SecurePass12345!")
                        .param("agreeTerms", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/registration-success"));
    }
}
