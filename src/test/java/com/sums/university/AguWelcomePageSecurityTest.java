package com.sums.university;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class AguWelcomePageSecurityTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @DisplayName("1. Anonymous user can access public AGU homepage at GET /")
    void testPublicHomepageAccessibleAnonymously() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/home"))
                .andExpect(model().attribute("activePage", "home"))
                .andExpect(model().attribute("isAuthenticated", false));
    }

    @Test
    @DisplayName("2. Anonymous user can access public university information routes")
    void testPublicInfoPagesAccessible() throws Exception {
        mockMvc.perform(get("/about"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/home"));

        mockMvc.perform(get("/programs"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/home"));

        mockMvc.perform(get("/admissions"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/home"));

        mockMvc.perform(get("/campus-life"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/home"));

        mockMvc.perform(get("/contact"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/home"));
    }

    @Test
    @DisplayName("3. Anonymous user can access advising and appointments page")
    void testPublicAppointmentsAccessible() throws Exception {
        mockMvc.perform(get("/appointments"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/appointments"))
                .andExpect(model().attribute("activePage", "appointments"));
    }

    @Test
    @DisplayName("4. Authenticated student visiting GET / sees personalized dashboard link")
    @WithMockUser(username = "menghong", roles = {"STUDENT"})
    void testAuthenticatedStudentOnHomepage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/home"))
                .andExpect(model().attribute("isAuthenticated", true))
                .andExpect(model().attribute("dashboardUrl", "/dashboard"));
    }

    @Test
    @DisplayName("5. Authenticated admin visiting GET / sees admin dashboard link")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testAuthenticatedAdminOnHomepage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/home"))
                .andExpect(model().attribute("isAuthenticated", true))
                .andExpect(model().attribute("dashboardUrl", "/admin/dashboard"));
    }

    @Test
    @DisplayName("6. Protected admin routes still block anonymous users and redirect to login")
    void testAdminRoutesStillProtected() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/login")));
    }

    @Test
    @DisplayName("7. Protected student dashboard still blocks anonymous users and redirects to login")
    void testStudentDashboardStillProtected() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/login")));
    }
}
