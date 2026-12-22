package com.sums.university.controller;

import com.sums.university.entity.Role;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.security.CustomUserDetails;
import com.sums.university.support.SecurityTestFixtures;
import com.sums.university.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class StudentDashboardControllerTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    private Student student1;
    private Student student2;
    private User user1;
    private User user2;
    private Role studentRole;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        studentRole = roleRepository.findByName(SecurityTestFixtures.ROLE_STUDENT).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_STUDENT);
            return roleRepository.save(r);
        });

        student1 = studentRepository.save(TestDataFactory.createStudent(
                "STU-DASH-1", "Dara", "Chan", "dara@agu.edu.kh", "012345678"
        ));
        user1 = userRepository.save(TestDataFactory.createStudentUser(
                "dara_student", "dara@agu.edu.kh", "pass123", studentRole, student1, passwordEncoder
        ));

        student2 = studentRepository.save(TestDataFactory.createStudent(
                "STU-DASH-2", "Bopha", "Keo", "bopha@agu.edu.kh", "098765432"
        ));
        user2 = userRepository.save(TestDataFactory.createStudentUser(
                "bopha_student", "bopha@agu.edu.kh", "pass123", studentRole, student2, passwordEncoder
        ));
    }

    @Test
    @DisplayName("1. Student loads own dashboard /dashboard with model attributes")
    void testStudentLoadsOwnDashboard() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(user1);

        mockMvc.perform(get("/dashboard").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard/index"))
                .andExpect(model().attributeExists("dashboard"))
                .andExpect(model().attribute("activeNav", "dashboard"));
    }

    @Test
    @DisplayName("2. Student attempting IDOR via ?studentId=other is blocked with redirect to /access-denied")
    void testStudentIdorAttemptBlocked() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(user1);

        mockMvc.perform(get("/dashboard")
                .param("studentId", student2.getId().toString())
                .with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/dashboard"));
    }

    @Test
    @DisplayName("3. Dashboard JSON API returns valid summary for authenticated student")
    void testDashboardApiSummary() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(user1);

        mockMvc.perform(get("/dashboard/api/summary")
                .param("studentId", student1.getId().toString())
                .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.currentStudent.studentCode").value("STU-DASH-1"));
    }

    @Test
    @DisplayName("4. Dashboard JSON API rejects IDOR attempt with 403 Forbidden")
    void testDashboardApiSummaryIdorRejected() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(user1);

        mockMvc.perform(get("/dashboard/api/summary")
                .param("studentId", student2.getId().toString())
                .with(user(userDetails))
                .header("Accept", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @DisplayName("5. Dashboard Analytics API returns metrics for student")
    void testDashboardAnalyticsApi() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(user1);

        mockMvc.perform(get("/dashboard/api/analytics")
                .param("studentId", student1.getId().toString())
                .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }
}
