package com.sums.university.controller;

import com.sums.university.entity.Role;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.support.SecurityTestFixtures;
import com.sums.university.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AdminUserControllerTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    private Role adminRole;
    private Role lecturerRole;
    private Role studentRole;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        adminRole = roleRepository.findByName(SecurityTestFixtures.ROLE_ADMIN).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_ADMIN);
            return roleRepository.save(r);
        });

        lecturerRole = roleRepository.findByName(SecurityTestFixtures.ROLE_LECTURER).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_LECTURER);
            return roleRepository.save(r);
        });

        studentRole = roleRepository.findByName(SecurityTestFixtures.ROLE_STUDENT).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_STUDENT);
            return roleRepository.save(r);
        });
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void invalidPaginationIsBoundedInsteadOfCausingServerErrors() throws Exception {
        var result = mockMvc.perform(get("/admin/users").param("page", "-1").param("size", "100000"))
                .andExpect(status().isOk()).andReturn();
        var page = (org.springframework.data.domain.Page<?>) result.getModelAndView().getModel().get("userPage");
        assertEquals(0, page.getNumber());
        assertEquals(100, page.getSize());
        mockMvc.perform(get("/admin/users").param("size", "0")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("1. Admin views /admin/users list with user accounts")
    void testAdminViewsAccountsList() throws Exception {
        userRepository.save(TestDataFactory.createActiveUser("admin_acct_u1", "u1@agu.edu.kh", "pass123", studentRole, passwordEncoder));

        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/users/list"))
                .andExpect(model().attributeExists("users"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("2. Admin creates a new User account via /admin/users")
    void testAdminCreatesUserAccount() throws Exception {
        mockMvc.perform(post("/admin/users")
                .with(csrf())
                .param("username", "dr_new_prof")
                .param("email", "dr_prof@agu.edu.kh")
                .param("password", "ProfPass123!")
                .param("confirmPassword", "ProfPass123!")
                .param("displayName", "Dr. Robert Frost")
                .param("roleName", "ROLE_LECTURER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        assertTrue(userRepository.existsByUsername("dr_new_prof"));
        User created = userRepository.findByUsernameOrEmail("dr_new_prof").orElseThrow();
        assertEquals("ROLE_LECTURER", created.getRole().getName());
        assertTrue(created.isEnabled());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("3. Admin links a Student record to a user account via /admin/student-linking/link")
    void testAdminLinksStudentToUser() throws Exception {
        Student student = studentRepository.save(TestDataFactory.createStudent(
                "STU-LINK-01", "Kim", "Meng", "meng_link@agu.edu.kh", "012888777"
        ));
        User user = userRepository.save(TestDataFactory.createActiveUser(
                "unlinked_user", "unlinked_test@agu.edu.kh", "pass123", studentRole, passwordEncoder
        ));

        mockMvc.perform(post("/admin/student-linking/link")
                .with(csrf())
                .param("userId", user.getId().toString())
                .param("studentId", student.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/student-linking"));

        User linked = userRepository.findById(user.getId()).orElseThrow();
        assertNotNull(linked.getStudent());
        assertEquals("STU-LINK-01", linked.getStudent().getStudentCode());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("4. Admin disables account via /admin/users/{id}/disable")
    void testAdminDisablesAccount() throws Exception {
        User target = userRepository.save(TestDataFactory.createActiveUser(
                "toggle_target", "toggle@agu.edu.kh", "pass123", studentRole, passwordEncoder
        ));
        assertTrue(target.isEnabled());

        mockMvc.perform(post("/admin/users/" + target.getId() + "/disable")
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        User updated = userRepository.findById(target.getId()).orElseThrow();
        assertFalse(updated.isEnabled());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("5. Admin locks account via /admin/users/{id}/lock")
    void testAdminLocksAccount() throws Exception {
        User target = userRepository.save(TestDataFactory.createActiveUser(
                "lock_target", "lock@agu.edu.kh", "pass123", studentRole, passwordEncoder
        ));
        assertFalse(target.isAccountLocked());

        mockMvc.perform(post("/admin/users/" + target.getId() + "/lock")
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        User updated = userRepository.findById(target.getId()).orElseThrow();
        assertTrue(updated.isAccountLocked());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("6. Admin views security audit logs /admin/audit-logs")
    void testAdminViewsAuditLogs() throws Exception {
        mockMvc.perform(get("/admin/audit-logs"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/audit-logs"))
                .andExpect(model().attributeExists("logs"));
    }
}
