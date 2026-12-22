package com.sums.university;

import com.sums.university.controller.AdminDashboardController;
import com.sums.university.dto.auth.CreateUserForm;
import com.sums.university.entity.Role;
import com.sums.university.entity.User;
import com.sums.university.repository.AuditLogRepository;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.service.UserAccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminDashboardControllerTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private AuditLogRepository auditLogRepository;
    @Mock
    private UserAccountService userAccountService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AdminDashboardController controller = new AdminDashboardController(
                userRepository,
                roleRepository,
                studentRepository,
                auditLogRepository,
                userAccountService
        );
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("1. GET /admin/dashboard returns 200 OK and metrics")
    void testAdminDashboard() throws Exception {
        when(studentRepository.count()).thenReturn(1L);
        when(userRepository.count()).thenReturn(3L);
        when(userRepository.countByRoleName("ROLE_ADMIN")).thenReturn(1L);
        when(userRepository.countByRoleName("ROLE_LECTURER")).thenReturn(1L);
        when(userRepository.countByRoleName("ROLE_STUDENT")).thenReturn(1L);
        when(auditLogRepository.findTop25ByOrderByCreatedAtDesc()).thenReturn(List.of());
        when(userRepository.findTop6ByOrderByIdDesc()).thenReturn(List.of());

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(model().attribute("totalStudents", 1L))
                .andExpect(model().attribute("totalUsers", 3L))
                .andExpect(model().attribute("adminCount", 1L));

        // Legacy view attributes must reuse the rich dashboard's existing queries.
        verify(studentRepository, times(1)).count();
        verify(userRepository, times(1)).count();
        verify(userRepository, times(1)).countByRoleName("ROLE_ADMIN");
        verify(userRepository, times(1)).countByRoleName("ROLE_LECTURER");
        verify(userRepository, times(1)).countByRoleName("ROLE_STUDENT");
        verify(auditLogRepository, times(1)).findTop25ByOrderByCreatedAtDesc();
    }

    @Test
    @DisplayName("2. GET /admin/accounts returns accounts list and create form")
    void testAccountManagement() throws Exception {
        when(userAccountService.searchUsers(any())).thenReturn(List.of());
        when(roleRepository.findAll()).thenReturn(List.of(new Role("ROLE_ADMIN", "Admin")));

        mockMvc.perform(get("/admin/accounts"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/accounts"))
                .andExpect(model().attributeExists("users"))
                .andExpect(model().attributeExists("roles"))
                .andExpect(model().attributeExists("createUserForm"));
    }

    @Test
    @DisplayName("3. POST /admin/accounts provisions new user and redirects")
    void testCreateUserAccountSuccess() throws Exception {
        when(userAccountService.createUser(any(CreateUserForm.class), anyString()))
                .thenReturn(new User());

        mockMvc.perform(post("/admin/accounts")
                        .param("username", "newfaculty")
                        .param("email", "faculty@sums.edu.kh")
                        .param("displayName", "Dr. Faculty")
                        .param("password", "SecurePassword123!")
                        .param("roleName", "ROLE_LECTURER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/accounts"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @DisplayName("4. POST /admin/accounts/{id}/toggle-status toggles account state and redirects")
    void testToggleUserStatus() throws Exception {
        mockMvc.perform(post("/admin/accounts/2/toggle-status"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/accounts"))
                .andExpect(flash().attributeExists("successMessage"));

        verify(userAccountService).toggleUserEnabled(eq(2L), anyLong(), anyString());
    }

    @Test
    @DisplayName("5. GET /admin/audit-logs returns audit log view")
    void testViewAuditLogs() throws Exception {
        when(auditLogRepository.findTop25ByOrderByCreatedAtDesc()).thenReturn(List.of());

        mockMvc.perform(get("/admin/audit-logs"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/audit-logs"))
                .andExpect(model().attributeExists("logs"));
    }
}
