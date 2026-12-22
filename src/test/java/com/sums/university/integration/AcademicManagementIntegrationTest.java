package com.sums.university.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class AcademicManagementIntegrationTest {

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
    @DisplayName("1. Admin accesses all academic management modules")
    void testAdminAccessesAllAcademicModules() throws Exception {
        mockMvc.perform(get("/departments")).andExpect(status().isOk());
        mockMvc.perform(get("/lecturers")).andExpect(status().isOk());
        mockMvc.perform(get("/courses")).andExpect(status().isOk());
        mockMvc.perform(get("/academic-years")).andExpect(status().isOk());
        mockMvc.perform(get("/semesters")).andExpect(status().isOk());
        mockMvc.perform(get("/sections")).andExpect(status().isOk());
        mockMvc.perform(get("/enrollments")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "lecturer", roles = {"LECTURER"})
    @DisplayName("2. Lecturer accesses academic directories but is blocked from admin configuration")
    void testLecturerAccessesDirectoriesOnly() throws Exception {
        // Allowed
        mockMvc.perform(get("/departments")).andExpect(status().isOk());
        mockMvc.perform(get("/lecturers")).andExpect(status().isOk());
        mockMvc.perform(get("/courses")).andExpect(status().isOk());

        // Blocked Admin-only modules
        mockMvc.perform(get("/academic-years")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/semesters")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/sections")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/enrollments")).andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("3. Student accesses academic directories but is blocked from admin configuration")
    void testStudentAccessesDirectoriesOnly() throws Exception {
        // Allowed
        mockMvc.perform(get("/departments")).andExpect(status().isOk());
        mockMvc.perform(get("/courses")).andExpect(status().isOk());

        // Blocked Admin-only modules
        mockMvc.perform(get("/academic-years")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/semesters")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/sections")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/enrollments")).andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("4. Unauthenticated user accessing academic modules is redirected to /login")
    void testUnauthenticatedRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/departments")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/courses")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/academic-years")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }
}
