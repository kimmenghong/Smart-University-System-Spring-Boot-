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
class ExaminationControllerSecurityTest {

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
                "admin_exam_sec", "admin_exam_sec@agu.edu.kh", "pass123", adminRole, passwordEncoder
        ));

        lecturerUser = userRepository.save(TestDataFactory.createActiveUser(
                "lec_exam_sec", "lec_exam_sec@agu.edu.kh", "pass123", lecturerRole, passwordEncoder
        ));

        studentUser = userRepository.save(TestDataFactory.createActiveUser(
                "stu_exam_sec", "stu_exam_sec@agu.edu.kh", "pass123", studentRole, passwordEncoder
        ));
    }

    @Test
    @DisplayName("1. Admin can access /admin/examinations")
    void testAdminAccessAdminExaminations() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(adminUser);

        mockMvc.perform(get("/admin/examinations").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("examinations/admin-dashboard"))
                .andExpect(model().attributeExists("assessments", "upcomingExams", "courses", "lecturers"));
    }

    @Test
    @DisplayName("2. Student is forbidden from /admin/examinations (Redirects to /access-denied, API returns 403)")
    void testStudentForbiddenFromAdminExaminations() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(studentUser);

        mockMvc.perform(get("/admin/examinations").with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/examinations"));

        mockMvc.perform(get("/admin/examinations").with(user(userDetails)).header("Accept", "application/json"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("3. Lecturer is forbidden from /admin/examinations (Redirects to /access-denied, API returns 403)")
    void testLecturerForbiddenFromAdminExaminations() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerUser);

        mockMvc.perform(get("/admin/examinations").with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/examinations"));

        mockMvc.perform(get("/admin/examinations").with(user(userDetails)).header("Accept", "application/json"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("4. Lecturer can access /lecturer/examinations")
    void testLecturerAccessLecturerExaminations() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerUser);

        mockMvc.perform(get("/lecturer/examinations").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("examinations/lecturer-dashboard"))
                .andExpect(model().attributeExists("assessments", "sections", "upcomingExams"));
    }

    @Test
    @DisplayName("5. Student is forbidden from /lecturer/examinations (Redirects to /access-denied, API returns 403)")
    void testStudentForbiddenFromLecturerExaminations() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(studentUser);

        mockMvc.perform(get("/lecturer/examinations").with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/lecturer/examinations"));

        mockMvc.perform(get("/lecturer/examinations").with(user(userDetails)).header("Accept", "application/json"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("6. Student can access /student/examinations")
    void testStudentAccessStudentExaminations() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(studentUser);

        mockMvc.perform(get("/student/examinations").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("examinations/student-dashboard"))
                .andExpect(model().attributeExists("exams"));
    }

    @Test
    @DisplayName("7. Lecturer is forbidden from /student/examinations (Redirects to /access-denied, API returns 403)")
    void testLecturerForbiddenFromStudentExaminations() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerUser);

        mockMvc.perform(get("/student/examinations").with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/student/examinations"));

        mockMvc.perform(get("/student/examinations").with(user(userDetails)).header("Accept", "application/json"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("8. Student cannot access /lecturer/examinations/new (Redirects to /access-denied)")
    void testStudentCannotCreateAssessment() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(studentUser);

        mockMvc.perform(get("/lecturer/examinations/new").with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/lecturer/examinations/new"));
    }

    @Test
    @DisplayName("9. Anonymous request to /admin/examinations redirects to /login")
    void testAnonymousRedirectsToLoginAdmin() throws Exception {
        mockMvc.perform(get("/admin/examinations"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("10. Anonymous request to /lecturer/examinations redirects to /login")
    void testAnonymousRedirectsToLoginLecturer() throws Exception {
        mockMvc.perform(get("/lecturer/examinations"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("11. Anonymous request to /student/examinations redirects to /login")
    void testAnonymousRedirectsToLoginStudent() throws Exception {
        mockMvc.perform(get("/student/examinations"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("12. POST without CSRF token is rejected by Spring Security")
    void testPostWithoutCsrfIsRejected() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerUser);

        // Without CSRF token, Spring Security redirects invalid session / rejects
        mockMvc.perform(post("/lecturer/examinations")
                        .with(user(userDetails))
                        .param("title", "Unauthorized Post Test")
                        .param("maxScore", "100.00")
                        .param("weightPercentage", "20.00"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("13. POST to /lecturer/examinations with CSRF token is accepted for processing")
    void testPostWithCsrfIsAccepted() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(lecturerUser);

        mockMvc.perform(post("/lecturer/examinations")
                        .with(user(userDetails))
                        .with(csrf())
                        .param("title", "CSRF Protected Assessment")
                        .param("maxScore", "100.00")
                        .param("weightPercentage", "20.00"))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    @DisplayName("14. Central /exams route renders role-specific examination index")
    void testExamsRouteRoleNavigation() throws Exception {
        CustomUserDetails adminDetails = new CustomUserDetails(adminUser);
        mockMvc.perform(get("/exams").with(user(adminDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("examinations/index"))
                .andExpect(model().attribute("isAdmin", true));

        CustomUserDetails lecDetails = new CustomUserDetails(lecturerUser);
        mockMvc.perform(get("/exams").with(user(lecDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("examinations/index"))
                .andExpect(model().attribute("isLecturer", true));

        CustomUserDetails stuDetails = new CustomUserDetails(studentUser);
        mockMvc.perform(get("/exams").with(user(stuDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("examinations/index"))
                .andExpect(model().attribute("isStudent", true));
    }
}
