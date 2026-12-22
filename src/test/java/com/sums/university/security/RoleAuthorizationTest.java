package com.sums.university.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.junit.jupiter.api.BeforeEach;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class RoleAuthorizationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    // ==========================================
    // 1. ADMINISTRATOR AUTHORIZATION
    // ==========================================

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Admin: Authorized access to /admin/dashboard")
    void testAdminCanAccessAdminDashboard() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Admin: Authorized access to user accounts /admin/accounts")
    void testAdminCanAccessUserAccounts() throws Exception {
        mockMvc.perform(get("/admin/accounts"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/accounts"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Admin: Authorized access to student CRUD list /students")
    void testAdminCanAccessStudentList() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/list"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Admin: Authorized access to create student /students/new")
    void testAdminCanAccessStudentNewForm() throws Exception {
        mockMvc.perform(get("/students/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/form"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Admin: Authorized access to academic years, semesters, sections, enrollments")
    void testAdminCanAccessAcademicModules() throws Exception {
        mockMvc.perform(get("/academic-years")).andExpect(status().isOk());
        mockMvc.perform(get("/semesters")).andExpect(status().isOk());
        mockMvc.perform(get("/sections")).andExpect(status().isOk());
        mockMvc.perform(get("/enrollments")).andExpect(status().isOk());
        mockMvc.perform(get("/reports")).andExpect(status().isOk());
    }

    // ==========================================
    // 2. LECTURER AUTHORIZATION & BOUNDARIES
    // ==========================================

    @Test
    @WithMockUser(username = "lecturer", roles = {"LECTURER"})
    @DisplayName("Lecturer: Authorized access to /lecturer/dashboard")
    void testLecturerCanAccessLecturerDashboard() throws Exception {
        mockMvc.perform(get("/lecturer/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("lecturer/dashboard"));
    }

    @Test
    @WithMockUser(username = "lecturer", roles = {"LECTURER"})
    @DisplayName("Lecturer: Authorized access to assigned classes /lecturer/classes")
    void testLecturerCanAccessClasses() throws Exception {
        mockMvc.perform(get("/lecturer/classes"))
                .andExpect(status().isOk())
                .andExpect(view().name("lecturer/classes"));
    }

    @Test
    @WithMockUser(username = "lecturer", roles = {"LECTURER"})
    @DisplayName("Lecturer: FORBIDDEN from accessing /admin/dashboard (Redirects to /access-denied)")
    void testLecturerCannotAccessAdminDashboard() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/dashboard"));
    }

    @Test
    @WithMockUser(username = "lecturer", roles = {"LECTURER"})
    @DisplayName("Lecturer: API 403 Forbidden from accessing /admin/dashboard with JSON Accept header")
    void testLecturerCannotAccessAdminDashboardApi() throws Exception {
        mockMvc.perform(get("/admin/dashboard").header("Accept", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    @WithMockUser(username = "lecturer", roles = {"LECTURER"})
    @DisplayName("Lecturer: FORBIDDEN from accessing /admin/accounts")
    void testLecturerCannotAccessAdminAccounts() throws Exception {
        mockMvc.perform(get("/admin/accounts"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/accounts"));
    }

    @Test
    @WithMockUser(username = "lecturer", roles = {"LECTURER"})
    @DisplayName("Lecturer: FORBIDDEN from creating students /students/new")
    void testLecturerCannotCreateStudent() throws Exception {
        mockMvc.perform(get("/students/new"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students/new"));
    }

    @Test
    @WithMockUser(username = "lecturer", roles = {"LECTURER"})
    @DisplayName("Lecturer: FORBIDDEN from accessing Admin-only academic routes")
    void testLecturerCannotAccessAdminAcademicModules() throws Exception {
        mockMvc.perform(get("/academic-years"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/academic-years"));

        mockMvc.perform(get("/semesters"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/semesters"));

        mockMvc.perform(get("/sections"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/sections"));

        mockMvc.perform(get("/enrollments"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/enrollments"));
    }

    // ==========================================
    // 3. STUDENT AUTHORIZATION & BOUNDARIES
    // ==========================================

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("Student: Authorized access to student dashboard /dashboard")
    void testStudentCanAccessStudentDashboard() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard/index"));
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("Student: FORBIDDEN from accessing /admin/dashboard")
    void testStudentCannotAccessAdminDashboard() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/dashboard"));
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("Student: API 403 Forbidden from accessing /admin/dashboard with JSON header")
    void testStudentCannotAccessAdminDashboardApi() throws Exception {
        mockMvc.perform(get("/admin/dashboard").header("Accept", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("Student: FORBIDDEN from accessing /lecturer/dashboard")
    void testStudentCannotAccessLecturerDashboard() throws Exception {
        mockMvc.perform(get("/lecturer/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/lecturer/dashboard"));
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("Student: FORBIDDEN from accessing /admin/accounts")
    void testStudentCannotAccessAdminAccounts() throws Exception {
        mockMvc.perform(get("/admin/accounts"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/accounts"));
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("Student: FORBIDDEN from creating students /students/new")
    void testStudentCannotCreateStudent() throws Exception {
        mockMvc.perform(get("/students/new"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students/new"));
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("Student: Authorized access to personal academic modules")
    void testStudentCanAccessAcademicModules() throws Exception {
        mockMvc.perform(get("/departments")).andExpect(status().isOk());
        mockMvc.perform(get("/courses")).andExpect(status().isOk());
        mockMvc.perform(get("/timetable")).andExpect(status().isOk());
        mockMvc.perform(get("/attendance")).andExpect(status().isOk());
        mockMvc.perform(get("/grades")).andExpect(status().isOk());
        mockMvc.perform(get("/fees")).andExpect(status().isOk());
        mockMvc.perform(get("/library")).andExpect(status().isOk());
    }
}
