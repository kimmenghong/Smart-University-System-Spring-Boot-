package com.sums.university.controller;

import com.sums.university.entity.Role;
import com.sums.university.entity.User;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.security.CustomUserDetails;
import com.sums.university.support.SecurityTestFixtures;
import com.sums.university.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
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
class LecturerDashboardControllerTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private com.sums.university.repository.StudentRepository studentRepository;

    private MockMvc mockMvc;

    private User lecturerUser;
    private Role lecturerRole;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        lecturerRole = roleRepository.findByName(SecurityTestFixtures.ROLE_LECTURER).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_LECTURER);
            return roleRepository.save(r);
        });

        lecturerUser = userRepository.save(TestDataFactory.createActiveUser(
                "prof_test_lecturer", "prof_test@agu.edu.kh", "pass123", lecturerRole, passwordEncoder
        ));
    }

    @Test
    @DisplayName("1. Lecturer views personalized Lecturer Dashboard")
    void testLecturerDashboardView() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerUser);

        mockMvc.perform(get("/lecturer/dashboard").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("lecturer/dashboard"))
                .andExpect(model().attributeExists("dashboard"))
                .andExpect(model().attributeExists("assignedClasses"))
                .andExpect(model().attributeExists("timetable"))
                .andExpect(model().attribute("activeNav", "dashboard"));
    }

    @Test
    void lecturerDashboardRosterIsEmptyWithoutAssignedEnrollments() throws Exception {
        studentRepository.saveAndFlush(TestDataFactory.createUniqueStudent());
        mockMvc.perform(get("/lecturer/dashboard").with(user(new CustomUserDetails(lecturerUser))))
                .andExpect(status().isOk())
                .andExpect(model().attribute("students", org.hamcrest.Matchers.empty()))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "No students are enrolled in your assigned classes yet.")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "Academic messaging is not available yet")));
    }

    @Test
    @DisplayName("2. Lecturer views assigned classes page /lecturer/classes")
    void testLecturerClassesView() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerUser);

        mockMvc.perform(get("/lecturer/classes").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("lecturer/classes"))
                .andExpect(model().attributeExists("assignedClasses"))
                .andExpect(model().attribute("activeNav", "classes"));
    }

    @Test
    @DisplayName("3. Unauthenticated access to /lecturer/dashboard redirects to /login")
    void testUnauthenticatedLecturerDashboardRedirects() throws Exception {
        mockMvc.perform(get("/lecturer/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}
