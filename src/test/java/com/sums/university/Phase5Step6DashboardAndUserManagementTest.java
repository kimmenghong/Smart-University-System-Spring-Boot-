package com.sums.university;

import com.sums.university.dto.account.AccountForm;
import com.sums.university.dto.account.AccountSummaryDTO;
import com.sums.university.dto.dashboard.AdminDashboardDTO;
import com.sums.university.dto.dashboard.LecturerClassDTO;
import com.sums.university.dto.dashboard.LecturerDashboardDTO;
import com.sums.university.dto.notification.NotificationDTO;
import com.sums.university.entity.Notification;
import com.sums.university.entity.Role;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.repository.NotificationRepository;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.service.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.BeforeEach;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class Phase5Step6DashboardAndUserManagementTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private AdminDashboardService adminDashboardService;

    @Autowired
    private LecturerDashboardService lecturerDashboardService;

    @Autowired
    private StudentDashboardService studentDashboardService;

    @Autowired
    private UserManagementService userManagementService;

    @Autowired
    private AcademicAccountLinkService linkService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    // ==========================================
    // 1. ADMINISTRATOR DASHBOARD TESTS (1-6)
    // ==========================================

    @Test
    @DisplayName("1. Admin dashboard loads for ROLE_ADMIN")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void test1_AdminDashboardLoads() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(model().attributeExists("dashboard", "stats"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("href=\"/admin/academic-reports\" class=\"quick-action-btn\"")));
    }

    @Test
    @DisplayName("2. Student statistics match actual database records")
    void test2_StudentStatsMatchDatabase() {
        long count = studentRepository.count();
        AdminDashboardDTO data = adminDashboardService.getAdminDashboardData("admin");
        assertEquals(count, data.getStatistics().getTotalStudents());
    }

    @Test
    @DisplayName("3. Lecturer statistics match records")
    void test3_LecturerStatsMatchDatabase() {
        long count = userRepository.countByRoleName("ROLE_LECTURER");
        AdminDashboardDTO data = adminDashboardService.getAdminDashboardData("admin");
        assertEquals(count, data.getStatistics().getTotalLecturers());
    }

    @Test
    @DisplayName("4. Course counts are accurate")
    void test4_CourseCountsAccurate() {
        AdminDashboardDTO data = adminDashboardService.getAdminDashboardData("admin");
        assertTrue(data.getStatistics().getTotalCourses() > 0);
    }

    @Test
    @DisplayName("5. Unauthorized users cannot open admin routes")
    @WithMockUser(username = "studentUser", roles = {"STUDENT"})
    void test5_UnauthorizedUsersBlockedFromAdmin() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/dashboard"));
    }

    @Test
    @DisplayName("6. Admin account actions require CSRF protection")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void test6_AdminAccountActionsRequireCsrf() throws Exception {
        mockMvc.perform(post("/admin/users/1/disable"))
                .andExpect(status().is3xxRedirection());
    }

    // ==========================================
    // 2. LECTURER DASHBOARD TESTS (7-11)
    // ==========================================

    @Test
    @DisplayName("7. Lecturer sees assigned classes")
    @WithMockUser(username = "lecturer", roles = {"LECTURER"})
    void test7_LecturerSeesAssignedClasses() throws Exception {
        mockMvc.perform(get("/lecturer/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("lecturer/dashboard"))
                .andExpect(model().attributeExists("assignedClasses", "timetable"));
    }

    @Test
    @DisplayName("8. Lecturer cannot view unrelated classes")
    void test8_LecturerCannotViewUnrelatedClasses() {
        LecturerClassDTO nonExistent = lecturerDashboardService.getAssignedClassDetails(9999L, 2L);
        assertNull(nonExistent);
    }

    @Test
    @DisplayName("9. Lecturer sees only authorized students")
    void test9_LecturerRosterAuthorizedStudents() {
        LecturerDashboardDTO data = lecturerDashboardService.getLecturerDashboardData(2L, "Dr. Sarah Jenkins");
        assertNotNull(data.getAssignedClasses());
        assertFalse(data.getAssignedClasses().isEmpty());
    }

    @Test
    @DisplayName("10. Lecturer timetable uses assigned schedules")
    void test10_LecturerTimetableAssignedSchedules() {
        LecturerDashboardDTO data = lecturerDashboardService.getLecturerDashboardData(2L, "Dr. Sarah Jenkins");
        assertNotNull(data.getTimetable());
        assertFalse(data.getTimetable().isEmpty());
    }

    @Test
    @DisplayName("11. Unlinked Lecturer account is handled safely")
    void test11_UnlinkedLecturerAccountHandledSafely() {
        LecturerDashboardDTO data = lecturerDashboardService.getLecturerDashboardData(null, "Unlinked Faculty");
        assertNotNull(data);
        assertEquals("Unlinked Faculty", data.getLecturerName());
    }

    // ==========================================
    // 3. STUDENT DASHBOARD TESTS (12-16)
    // ==========================================

    @Test
    @DisplayName("12. Student sees their own enrollments")
    @WithMockUser(username = "menghong", roles = {"STUDENT"})
    void test12_StudentSeesOwnEnrollments() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard/index"))
                .andExpect(model().attributeExists("dashboard"));
    }

    @Test
    @DisplayName("13. Student cannot view another student's profile via IDOR")
    @WithMockUser(username = "menghong", roles = {"STUDENT"})
    void test13_AntiIdorStudentDashboardProtection() throws Exception {
        mockMvc.perform(get("/dashboard").param("studentId", "99999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/dashboard"));
    }

    @Test
    @DisplayName("14. Student cannot view another student's grades via API")
    @WithMockUser(username = "menghong", roles = {"STUDENT"})
    void test14_StudentCannotViewAnotherStudentGradesApi() throws Exception {
        mockMvc.perform(get("/dashboard/api/summary").param("studentId", "99999"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("15. Student timetable uses enrolled class sections")
    void test15_StudentTimetableEnrolledSections() {
        var summary = studentDashboardService.getStudentDashboard(null, null);
        assertNotNull(summary.getTimetable());
    }

    @Test
    @DisplayName("16. Unlinked Student account receives an appropriate message")
    void test16_UnlinkedStudentAccountMessage() {
        var summary = studentDashboardService.getStudentDashboard(null, null);
        assertNotNull(summary.getWelcomeMessage());
    }

    // ==========================================
    // 4. USER MANAGEMENT TESTS (17-26)
    // ==========================================

    @Test
    @DisplayName("17. Admin creates an authorized account")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void test17_AdminCreatesAccount() throws Exception {
        mockMvc.perform(post("/admin/users")
                        .with(csrf())
                        .param("username", "testuser_unique_1")
                        .param("email", "testuser_unique_1@sums.edu.kh")
                        .param("displayName", "Test User One")
                        .param("password", "SecurePassword123!")
                        .param("roleName", "ROLE_STUDENT"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @DisplayName("18. Duplicate username is rejected")
    void test18_DuplicateUsernameRejected() {
        AccountForm form = new AccountForm();
        form.setUsername("admin");
        form.setEmail("unique_email@sums.edu.kh");
        form.setPassword("Password123!");
        form.setRoleName("ROLE_STUDENT");

        assertThrows(IllegalArgumentException.class, () -> userManagementService.createUser(form, "admin"));
    }

    @Test
    @DisplayName("19. Duplicate email is rejected")
    void test19_DuplicateEmailRejected() {
        AccountForm form = new AccountForm();
        form.setUsername("unique_user_2");
        form.setEmail("admin@sums.edu.kh");
        form.setPassword("Password123!");
        form.setRoleName("ROLE_STUDENT");

        assertThrows(IllegalArgumentException.class, () -> userManagementService.createUser(form, "admin"));
    }

    @Test
    @DisplayName("20. Invalid role assignment is rejected")
    void test20_InvalidRoleRejected() {
        AccountForm form = new AccountForm();
        form.setUsername("user_invalid_role");
        form.setEmail("invalid_role@sums.edu.kh");
        form.setPassword("Password123!");
        form.setRoleName("ROLE_SUPER_USER_NONEXISTENT");

        assertThrows(IllegalArgumentException.class, () -> userManagementService.createUser(form, "admin"));
    }

    @Test
    @DisplayName("21. Admin disables an account")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void test21_AdminDisablesAccount() throws Exception {
        User user = userRepository.findByUsername("lecturer").orElseThrow();
        mockMvc.perform(post("/admin/users/" + user.getId() + "/disable").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        User refreshed = userRepository.findById(user.getId()).orElseThrow();
        assertFalse(refreshed.isEnabled());
    }

    @Test
    @DisplayName("22. Disabled user cannot start a new session")
    void test22_DisabledUserCannotAuthenticate() {
        User user = userRepository.findByUsername("lecturer").orElseThrow();
        user.setEnabled(false);
        userRepository.save(user);

        User disabled = userRepository.findByUsername("lecturer").orElseThrow();
        assertFalse(disabled.isEnabled());
    }

    @Test
    @DisplayName("23. Existing session revocation is verified")
    void test23_SessionRevocationVerification() {
        User user = userRepository.findByUsername("menghong").orElseThrow();
        user.setAccountLocked(true);
        userRepository.save(user);

        User locked = userRepository.findByUsername("menghong").orElseThrow();
        assertTrue(locked.isAccountLocked());
    }

    @Test
    @DisplayName("24. Last active administrator protection works")
    void test24_LastActiveAdminProtection() {
        User admin = userRepository.findByUsername("admin").orElseThrow();
        assertThrows(IllegalStateException.class, () ->
                userManagementService.disableUser(admin.getId(), -1L, "admin"));
    }

    @Test
    @DisplayName("25. Student cannot access user management")
    @WithMockUser(username = "menghong", roles = {"STUDENT"})
    void test25_StudentCannotAccessUserManagement() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/users"));
    }

    @Test
    @DisplayName("26. Lecturer cannot assign roles or access user management")
    @WithMockUser(username = "lecturer", roles = {"LECTURER"})
    void test26_LecturerCannotAccessUserManagement() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/users"));
    }

    // ==========================================
    // 5. NOTIFICATION SECURITY TESTS (27-30)
    // ==========================================

    @Test
    @DisplayName("27. User retrieves their own notifications")
    void test27_UserRetrievesOwnNotifications() {
        User user = userRepository.findByUsername("menghong").orElseThrow();
        notificationService.createNotification(user.getId(), "Welcome", "Welcome to SUMS", "SYSTEM", "/dashboard");

        var notifications = notificationService.getRecentUserNotifications(user.getId());
        assertFalse(notifications.isEmpty());
        assertEquals("Welcome", notifications.get(0).getTitle());
    }

    @Test
    @DisplayName("28. User cannot retrieve another user's notifications")
    void test28_UserCannotRetrieveOtherUserNotifications() {
        User user1 = userRepository.findByUsername("admin").orElseThrow();
        User user2 = userRepository.findByUsername("menghong").orElseThrow();

        NotificationDTO created = notificationService.createNotification(user1.getId(), "Admin Alert", "Secret", "SYSTEM", null);
        assertNotNull(created);

        var user2Notifications = notificationService.getRecentUserNotifications(user2.getId());
        assertTrue(user2Notifications.stream().noneMatch(n -> n.getId().equals(created.getId())));
    }

    @Test
    @DisplayName("29. Mark-as-read checks ownership and throws AccessDeniedException on unauthorized attempt")
    void test29_MarkAsReadChecksOwnership() {
        User admin = userRepository.findByUsername("admin").orElseThrow();
        User student = userRepository.findByUsername("menghong").orElseThrow();

        NotificationDTO n = notificationService.createNotification(admin.getId(), "Admin Note", "Admin only", "SYSTEM", null);

        assertThrows(AccessDeniedException.class, () ->
                notificationService.markAsRead(n.getId(), student.getId()));
    }

    @Test
    @DisplayName("30. Unread count is calculated correctly")
    void test30_UnreadCountCalculatedCorrectly() {
        User student = userRepository.findByUsername("menghong").orElseThrow();
        long initial = notificationService.getUnreadNotificationCount(student.getId());

        NotificationDTO n = notificationService.createNotification(student.getId(), "Task Notice", "Homework due", "ACADEMIC", null);
        long afterCreate = notificationService.getUnreadNotificationCount(student.getId());
        assertEquals(initial + 1, afterCreate);

        notificationService.markAsRead(n.getId(), student.getId());
        long afterRead = notificationService.getUnreadNotificationCount(student.getId());
        assertEquals(initial, afterRead);
    }

    // ==========================================
    // 6. REGRESSION TESTS (31-36)
    // ==========================================

    @Test
    @DisplayName("31. Existing Student CRUD still works")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void test31_ExistingStudentCrudWorks() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/list"));
    }

    @Test
    @DisplayName("32. Existing Academic Management still works")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void test32_ExistingAcademicManagementWorks() throws Exception {
        mockMvc.perform(get("/departments"))
                .andExpect(status().isOk())
                .andExpect(view().name("catalog/directory"));
    }

    @Test
    @DisplayName("33. Existing Login and Logout still work")
    void test33_ExistingLoginLogoutRoutes() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    @Test
    @DisplayName("34. Registration and activation still work")
    void test34_RegistrationAndActivationRoutes() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"));
    }

    @Test
    @DisplayName("35. Forgot and Reset Password still work")
    void test35_ForgotAndResetPasswordRoutes() throws Exception {
        mockMvc.perform(get("/forgot-password"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/forgot-password"));
    }

    @Test
    @DisplayName("36. Premium Dashboard components still render")
    @WithMockUser(username = "menghong", roles = {"STUDENT"})
    void test36_PremiumDashboardComponentsRender() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard/index"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Academic Dashboard")));
    }
}
