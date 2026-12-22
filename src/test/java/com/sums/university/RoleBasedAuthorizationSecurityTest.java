package com.sums.university;

import com.sums.university.entity.Role;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.repository.AuditLogRepository;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.security.AcademicAccessService;
import com.sums.university.security.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RoleBasedAuthorizationSecurityTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AcademicAccessService academicAccessService;

    private MockMvc mockMvc;

    @Autowired private com.sums.university.repository.CourseRepository courses;
    @Autowired private com.sums.university.repository.ClassSectionRepository sections;
    @Autowired private com.sums.university.repository.EnrollmentRepository enrollments;
    private Student student1;
    private Student student2;
    private User adminUser;
    private User lecturerUser;
    private User studentUser1;
    private User studentUser2;
    private User unlinkedStudentUser;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        // 1. Roles
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN", "Administrator")));
        Role lecturerRole = roleRepository.findByName("ROLE_LECTURER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_LECTURER", "Lecturer")));
        Role studentRole = roleRepository.findByName("ROLE_STUDENT")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_STUDENT", "Student")));

        // 2. Academic Students
        student1 = studentRepository.findByStudentCode("SUMS101")
                .orElseGet(() -> studentRepository.save(new Student("SUMS101", "Meng", "Hong", "menghong@sums.edu.kh", "012111222")));

        student2 = studentRepository.findByStudentCode("SUMS102")
                .orElseGet(() -> studentRepository.save(new Student("SUMS102", "Dara", "Sok", "dara@sums.edu.kh", "012333444")));

        // 3. Admin Account
        adminUser = userRepository.findByUsername("rbac_admin")
                .orElseGet(() -> {
                    User u = new User("rbac_admin", "admin@rbac.sums.kh", passwordEncoder.encode("AdminPass12345!"), adminRole, "System Admin");
                    u.setEnabled(true);
                    u.setEmailVerified(true);
                    return userRepository.save(u);
                });

        // 4. Lecturer Account
        lecturerUser = userRepository.findByUsername("rbac_lecturer")
                .orElseGet(() -> {
                    User u = new User("rbac_lecturer", "lecturer@rbac.sums.kh", passwordEncoder.encode("LecturerPass12345!"), lecturerRole, "Dr. Sarah");
                    u.setEnabled(true);
                    u.setEmailVerified(true);
                    return userRepository.save(u);
                });

        // 5. Student Account 1 (linked to Student 1)
        studentUser1 = userRepository.findByUsername("rbac_student1")
                .orElseGet(() -> {
                    User u = new User("rbac_student1", "student1@rbac.sums.kh", passwordEncoder.encode("StudentPass12345!"), studentRole, "Meng Hong");
                    u.setEnabled(true);
                    u.setEmailVerified(true);
                    u.setStudent(student1);
                    return userRepository.save(u);
                });

        // 6. Student Account 2 (linked to Student 2)
        studentUser2 = userRepository.findByUsername("rbac_student2")
                .orElseGet(() -> {
                    User u = new User("rbac_student2", "student2@rbac.sums.kh", passwordEncoder.encode("StudentPass12345!"), studentRole, "Dara Sok");
                    u.setEnabled(true);
                    u.setEmailVerified(true);
                    u.setStudent(student2);
                    return userRepository.save(u);
                });

        // 7. Unlinked Student User
        unlinkedStudentUser = userRepository.findByUsername("rbac_unlinked")
                .orElseGet(() -> {
                    User u = new User("rbac_unlinked", "unlinked@rbac.sums.kh", passwordEncoder.encode("StudentPass12345!"), studentRole, "New Student");
                    u.setEnabled(true);
                    u.setEmailVerified(true);
                    u.setStudent(null);
                    return userRepository.save(u);
                });
    }

    // =========================================================================
    // 1. ANONYMOUS ACCESS TO PROTECTED ROUTES
    // =========================================================================

    @Test
    @DisplayName("1. Anonymous request to /admin/dashboard redirects to /login")
    void testAnonymousAccessToAdminDashboardRedirects() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("2. Anonymous request to /lecturer/dashboard redirects to /login")
    void testAnonymousAccessToLecturerDashboardRedirects() throws Exception {
        mockMvc.perform(get("/lecturer/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("3. Anonymous request to /dashboard redirects to /login")
    void testAnonymousAccessToStudentDashboardRedirects() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("4. Anonymous request to /students redirects to /login")
    void testAnonymousAccessToStudentsRedirects() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("5. Anonymous request to /profile redirects to /login")
    void testAnonymousAccessToProfileRedirects() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    // =========================================================================
    // 2. ADMINISTRATOR LOGIN & PERMISSIONS
    // =========================================================================

    @Test
    @WithMockUser(username = "rbac_admin", roles = {"ADMIN"})
    @DisplayName("6. Administrator accessing /admin/dashboard returns HTTP 200 OK")
    void testAdminAccessesAdminDashboard() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"));
    }

    @Test
    @WithMockUser(username = "rbac_admin", roles = {"ADMIN"})
    @DisplayName("7. Administrator accessing /admin/accounts returns HTTP 200 OK")
    void testAdminAccessesAccountManagement() throws Exception {
        mockMvc.perform(get("/admin/accounts"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/accounts"));
    }

    @Test
    @WithMockUser(username = "rbac_admin", roles = {"ADMIN"})
    @DisplayName("8. Administrator accessing /students returns HTTP 200 OK")
    void testAdminAccessesStudentList() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/list"));
    }

    @Test
    @WithMockUser(username = "rbac_admin", roles = {"ADMIN"})
    @DisplayName("9. Administrator accessing /students/new returns HTTP 200 OK")
    void testAdminAccessesStudentCreateForm() throws Exception {
        mockMvc.perform(get("/students/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/form"));
    }

    @Test
    @WithMockUser(username = "rbac_admin", roles = {"ADMIN"})
    @DisplayName("10. Administrator accessing /departments returns HTTP 200 OK")
    void testAdminAccessesDepartments() throws Exception {
        mockMvc.perform(get("/departments"))
                .andExpect(status().isOk())
                .andExpect(view().name("catalog/directory"));
    }

    // =========================================================================
    // 3. LECTURER LOGIN & PERMISSIONS
    // =========================================================================

    @Test
    @WithMockUser(username = "rbac_lecturer", roles = {"LECTURER"})
    @DisplayName("11. Lecturer accessing /lecturer/dashboard returns HTTP 200 OK")
    void testLecturerAccessesLecturerDashboard() throws Exception {
        mockMvc.perform(get("/lecturer/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("lecturer/dashboard"));
    }

    @Test
    @WithMockUser(username = "rbac_lecturer", roles = {"LECTURER"})
    @DisplayName("12. Lecturer accessing /students roster returns HTTP 200 OK")
    void testLecturerAccessesStudentRoster() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/list"));
    }

    @Test
    @WithMockUser(username = "rbac_lecturer", roles = {"LECTURER"})
    @DisplayName("13. Lecturer attempting /admin/dashboard is blocked with redirect to /access-denied")
    void testLecturerBlockedFromAdminDashboard() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/dashboard"));
    }

    @Test
    @WithMockUser(username = "rbac_lecturer", roles = {"LECTURER"})
    @DisplayName("14. Lecturer attempting to create student (POST /students) is blocked with redirect to /access-denied")
    void testLecturerBlockedFromCreatingStudent() throws Exception {
        mockMvc.perform(post("/students")
                        .with(csrf())
                        .param("studentCode", "SUMS_FORBIDDEN")
                        .param("firstName", "Hacked")
                        .param("lastName", "Student")
                        .param("email", "hacked@example.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students"));
    }

    @Test
    @WithMockUser(username = "rbac_lecturer", roles = {"LECTURER"})
    @DisplayName("15. Lecturer attempting to delete student (POST /students/{id}/delete) is blocked with redirect to /access-denied")
    void testLecturerBlockedFromDeletingStudent() throws Exception {
        mockMvc.perform(post("/students/" + student1.getId() + "/delete")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students/" + student1.getId() + "/delete"));
    }

    // =========================================================================
    // 4. STUDENT LOGIN & PERMISSIONS
    // =========================================================================

    @Test
    @DisplayName("16. Authenticated Student accessing /dashboard returns HTTP 200 OK")
    void testStudentAccessesDashboard() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(studentUser1);
        mockMvc.perform(get("/dashboard").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard/index"));
    }

    @Test
    @WithMockUser(username = "rbac_student1", roles = {"STUDENT"})
    @DisplayName("17. Student attempting /admin/dashboard is blocked with redirect to /access-denied")
    void testStudentBlockedFromAdminDashboard() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/dashboard"));
    }

    @Test
    @WithMockUser(username = "rbac_student1", roles = {"STUDENT"})
    @DisplayName("18. Student attempting /lecturer/dashboard is blocked with redirect to /access-denied")
    void testStudentBlockedFromLecturerDashboard() throws Exception {
        mockMvc.perform(get("/lecturer/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/lecturer/dashboard"));
    }

    @Test
    @WithMockUser(username = "rbac_student1", roles = {"STUDENT"})
    @DisplayName("19. Student attempting unrestricted /students directory is blocked with redirect to /access-denied")
    void testStudentBlockedFromUnrestrictedStudentList() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students"));
    }

    @Test
    @WithMockUser(username = "rbac_student1", roles = {"STUDENT"})
    @DisplayName("20. Student attempting to delete student is blocked with redirect to /access-denied")
    void testStudentBlockedFromDeletingStudent() throws Exception {
        mockMvc.perform(post("/students/" + student1.getId() + "/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students/" + student1.getId() + "/delete"));
    }

    // =========================================================================
    // 5. STUDENT OWNERSHIP & IDOR CHECKS
    // =========================================================================

    @Test
    @DisplayName("21. Student 1 viewing own verified record /students/{ownId} returns HTTP 200 OK")
    void testStudentCanViewOwnRecord() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(studentUser1);
        mockMvc.perform(get("/students/" + student1.getId()).with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("students/details"))
                .andExpect(model().attributeExists("student"));
    }

    @Test
    @DisplayName("22. Student 1 attempting to view Student 2 record /students/{otherId} is blocked by IDOR protection")
    void testStudentBlockedFromViewingOtherStudentRecord() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(studentUser1);
        mockMvc.perform(get("/students/" + student2.getId()).with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students/" + student2.getId()));
    }

    @Test
    @DisplayName("23. Student 1 attempting to view Student 2 dashboard /dashboard?studentId={otherId} is blocked by IDOR protection")
    void testStudentBlockedFromViewingOtherStudentDashboard() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(studentUser1);
        mockMvc.perform(get("/dashboard").param("studentId", student2.getId().toString()).with(user(userDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/dashboard"));
    }

    @Test
    @DisplayName("24. Student 1 calling dashboard API /dashboard/api/summary?studentId={otherId} receives HTTP 403 Forbidden JSON")
    void testStudentBlockedFromOtherStudentApiSummary() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(studentUser1);
        mockMvc.perform(get("/dashboard/api/summary")
                        .param("studentId", student2.getId().toString())
                        .header("Accept", MediaType.APPLICATION_JSON_VALUE)
                        .with(user(userDetails)))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    @DisplayName("25. Student 1 calling dashboard API /dashboard/api/analytics?studentId={otherId} receives HTTP 403 Forbidden JSON")
    void testStudentBlockedFromOtherStudentApiAnalytics() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(studentUser1);
        mockMvc.perform(get("/dashboard/api/analytics")
                        .param("studentId", student2.getId().toString())
                        .header("Accept", MediaType.APPLICATION_JSON_VALUE)
                        .with(user(userDetails)))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    // =========================================================================
    // 6. REST API 401 & 403 BEHAVIOR
    // =========================================================================

    @Test
    @DisplayName("26. Anonymous request to API /dashboard/api/summary returns HTTP 401 Unauthorized JSON")
    void testAnonymousApiReturns401Json() throws Exception {
        mockMvc.perform(get("/dashboard/api/summary")
                        .header("Accept", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    // =========================================================================
    // 7. CSRF PROTECTION & STATE-CHANGING ENDPOINTS
    // =========================================================================

    @Test
    @WithMockUser(username = "rbac_admin", roles = {"ADMIN"})
    @DisplayName("27. State-changing POST with invalid CSRF token is rejected with redirect to /access-denied")
    void testPostWithoutCsrfRejected() throws Exception {
        mockMvc.perform(post("/students")
                        .with(csrf().useInvalidToken())
                        .param("studentCode", "SUMS_NOCSRF")
                        .param("firstName", "No")
                        .param("lastName", "Csrf")
                        .param("email", "nocsrf@example.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students"));
    }

    // =========================================================================
    // 8. UNLINKED STUDENT ACCOUNT HANDLING
    // =========================================================================

    @Test
    @DisplayName("28. Unlinked student account accessing /dashboard loads gracefully without crash")
    void testUnlinkedStudentDashboardLoadsGracefully() throws Exception {
        CustomUserDetails userDetails = new CustomUserDetails(unlinkedStudentUser);
        mockMvc.perform(get("/dashboard").with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard/index"))
                .andExpect(model().attributeExists("dashboard"));
    }

    // =========================================================================
    // 9. AUDIT LOGGING OF ACCESS DENIED
    // =========================================================================

    @Test
    @WithMockUser(username = "rbac_student1", roles = {"STUDENT"})
    @DisplayName("29. Access denied events are recorded in the security audit logs")
    void testAccessDeniedEventLogged() throws Exception {
        long beforeCount = auditLogRepository.count();

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection());

        long afterCount = auditLogRepository.count();
        assertThat(afterCount).isGreaterThan(beforeCount);
    }

    // =========================================================================
    // 10. ACADEMIC ACCESS SERVICE UNIT LOGIC
    // =========================================================================

    @Test
    @DisplayName("30. AcademicAccessService logic verifies ownership and rejects cross-student access")
    void testAcademicAccessServiceLogic() {
        var course = courses.save(new com.sums.university.entity.Course("RBAC-STEP10", "Ownership", 3, "Test Department", "Fixture"));
        var section = sections.save(new com.sums.university.entity.ClassSection(course, "OWN", lecturerUser, "2026/2027", "Semester II", 30, "Test Room"));
        enrollments.save(new com.sums.university.entity.Enrollment(student1, section, com.sums.university.entity.EnrollmentStatus.ENROLLED));
        CustomUserDetails adminDetails = new CustomUserDetails(adminUser);
        Authentication adminAuth = new UsernamePasswordAuthenticationToken(adminDetails, null, adminDetails.getAuthorities());

        CustomUserDetails studentDetails1 = new CustomUserDetails(studentUser1);
        Authentication studentAuth1 = new UsernamePasswordAuthenticationToken(studentDetails1, null, studentDetails1.getAuthorities());

        CustomUserDetails lecturerDetails = new CustomUserDetails(lecturerUser);
        Authentication lecturerAuth = new UsernamePasswordAuthenticationToken(lecturerDetails, null, lecturerDetails.getAuthorities());

        // Admin checks
        assertThat(academicAccessService.canViewStudent(adminAuth, student1.getId())).isTrue();
        assertThat(academicAccessService.canViewStudent(adminAuth, student2.getId())).isTrue();
        assertThat(academicAccessService.canEditStudent(adminAuth, student1.getId())).isTrue();
        assertThat(academicAccessService.canDeleteStudent(adminAuth, student1.getId())).isTrue();

        // Student checks: own record vs other record
        assertThat(academicAccessService.canViewStudent(studentAuth1, student1.getId())).isTrue();
        assertThat(academicAccessService.canViewStudent(studentAuth1, student2.getId())).isFalse();
        assertThat(academicAccessService.canEditStudent(studentAuth1, student1.getId())).isFalse();
        assertThat(academicAccessService.canDeleteStudent(studentAuth1, student1.getId())).isFalse();
        assertThat(academicAccessService.canUpdateGrades(studentAuth1, 1L)).isFalse();
        assertThat(academicAccessService.canUpdateAttendance(studentAuth1, 1L)).isFalse();

        // Lecturer checks
        assertThat(academicAccessService.canViewStudent(lecturerAuth, student1.getId())).isTrue();
        assertThat(academicAccessService.canEditStudent(lecturerAuth, student1.getId())).isFalse();
        assertThat(academicAccessService.canDeleteStudent(lecturerAuth, student1.getId())).isFalse();
        assertThat(academicAccessService.canUpdateGrades(lecturerAuth, section.getId())).isTrue();
        assertThat(academicAccessService.canUpdateAttendance(lecturerAuth, section.getId())).isTrue();
    }
}
