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

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TimetableControllerSecurityTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    private User adminUser;
    private User lecturerUser;
    private User studentUser;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        Role adminRole = roleRepository.findByName(SecurityTestFixtures.ROLE_ADMIN).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_ADMIN);
            return roleRepository.save(r);
        });

        Role lecturerRole = roleRepository.findByName(SecurityTestFixtures.ROLE_LECTURER).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_LECTURER);
            return roleRepository.save(r);
        });

        Role studentRole = roleRepository.findByName(SecurityTestFixtures.ROLE_STUDENT).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_STUDENT);
            return roleRepository.save(r);
        });

        adminUser = userRepository.save(TestDataFactory.createActiveUser(
                "admin_tt_test", "admin_tt@agu.edu.kh", "pass123", adminRole, passwordEncoder
        ));

        lecturerUser = userRepository.save(TestDataFactory.createActiveUser(
                "lec_tt_test", "lec_tt@agu.edu.kh", "pass123", lecturerRole, passwordEncoder
        ));

        studentUser = userRepository.save(TestDataFactory.createActiveUser(
                "stu_tt_test", "stu_tt@agu.edu.kh", "pass123", studentRole, passwordEncoder
        ));
    }

    @Test
    @DisplayName("1. Admin can access /timetable and /admin/timetable")
    void testAdminAccessTimetable() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(adminUser);

        mockMvc.perform(get("/timetable").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("timetable/index"))
                .andExpect(model().attribute("isAdmin", true))
                .andExpect(model().attributeExists("slots", "slotsByDay"));

        mockMvc.perform(get("/admin/timetable").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("timetable/index"));
    }

    @Test
    @DisplayName("2. Admin can access /timetable/new form")
    void testAdminAccessNewScheduleForm() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(adminUser);

        mockMvc.perform(get("/timetable/new").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("timetable/form"))
                .andExpect(model().attribute("isEdit", false))
                .andExpect(model().attributeExists("form", "sections", "days"));
    }

    @Test
    @DisplayName("3. Admin can access /admin/classrooms directory and form")
    void testAdminAccessClassrooms() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(adminUser);

        mockMvc.perform(get("/admin/classrooms").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("classrooms/list"))
                .andExpect(model().attributeExists("classrooms"));

        mockMvc.perform(get("/admin/classrooms/new").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("classrooms/form"))
                .andExpect(model().attribute("isEdit", false));
    }

    @Test
    @DisplayName("4. Lecturer can access /lecturer/timetable and /timetable")
    void testLecturerAccessTimetable() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerUser);

        mockMvc.perform(get("/lecturer/timetable").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("timetable/index"))
                .andExpect(model().attribute("isLecturer", true));

        mockMvc.perform(get("/timetable").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("timetable/index"));
    }

    @Test
    @DisplayName("5. Lecturer is forbidden from accessing /timetable/new and /admin/classrooms")
    void testLecturerForbiddenFromAdminEndpoints() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerUser);

        // Web access denied redirects to /access-denied
        mockMvc.perform(get("/timetable/new").with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/timetable/new"));

        mockMvc.perform(get("/admin/classrooms").with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/classrooms"));

        // API access denied returns HTTP 403 Forbidden
        mockMvc.perform(get("/admin/classrooms").with(user(userDetails)).header("Accept", "application/json"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("6. Student can access /student/timetable and /timetable")
    void testStudentAccessTimetable() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(studentUser);

        mockMvc.perform(get("/student/timetable").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("timetable/index"))
                .andExpect(model().attribute("isStudent", true));

        mockMvc.perform(get("/timetable").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("timetable/index"));
    }

    @Test
    @DisplayName("7. Student is forbidden from accessing /timetable/new and /admin/classrooms")
    void testStudentForbiddenFromAdminEndpoints() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(studentUser);

        // Web access denied redirects to /access-denied
        mockMvc.perform(get("/timetable/new").with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/timetable/new"));

        mockMvc.perform(get("/admin/classrooms").with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/classrooms"));

        // API access denied returns HTTP 403 Forbidden
        mockMvc.perform(get("/admin/classrooms").with(user(userDetails)).header("Accept", "application/json"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("8. Unauthenticated request to /timetable redirects to /login")
    void testUnauthenticatedRedirect() throws Exception {
        mockMvc.perform(get("/timetable"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("9. Schedule POST without CSRF or invalid token is rejected by Spring Security")
    void testCsrfProtectionEnforced() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(adminUser);

        // POST without CSRF token redirects to session expired / login
        mockMvc.perform(post("/timetable")
                        .with(user(userDetails))
                        .param("classSectionId", "1")
                        .param("classroom", "Lab 205")
                        .param("dayOfWeek", "MONDAY")
                        .param("startTime", "08:30")
                        .param("endTime", "10:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?expired=true"));

        // POST with invalid CSRF token redirects to /access-denied
        mockMvc.perform(post("/timetable")
                        .with(user(userDetails))
                        .with(csrf().useInvalidToken())
                        .param("classSectionId", "1")
                        .param("classroom", "Lab 205")
                        .param("dayOfWeek", "MONDAY")
                        .param("startTime", "08:30")
                        .param("endTime", "10:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/timetable"));
    }
}
