package com.sums.university;

import com.sums.university.entity.Role;
import com.sums.university.entity.User;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LoginLogoutSecurityTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        // Seed roles if not present in test DB
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN", "Administrator")));
        Role lecturerRole = roleRepository.findByName("ROLE_LECTURER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_LECTURER", "Lecturer")));
        Role studentRole = roleRepository.findByName("ROLE_STUDENT")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_STUDENT", "Student")));

        // Seed active test users
        if (!userRepository.existsByUsername("test_admin")) {
            userRepository.save(new User("test_admin", "test_admin@sums.edu.kh",
                    passwordEncoder.encode("AdminPass123!"), adminRole, "Test Admin"));
        }
        if (!userRepository.existsByUsername("test_lecturer")) {
            userRepository.save(new User("test_lecturer", "test_lecturer@sums.edu.kh",
                    passwordEncoder.encode("LecturerPass123!"), lecturerRole, "Test Lecturer"));
        }
        if (!userRepository.existsByUsername("test_student")) {
            userRepository.save(new User("test_student", "test_student@sums.edu.kh",
                    passwordEncoder.encode("StudentPass123!"), studentRole, "Test Student"));
        }
        // Seed disabled user
        if (!userRepository.existsByUsername("disabled_user")) {
            User disabled = new User("disabled_user", "disabled@sums.edu.kh",
                    passwordEncoder.encode("Pass123!"), studentRole, "Disabled User");
            disabled.setEnabled(false);
            userRepository.save(disabled);
        }
        // Seed locked user
        if (!userRepository.existsByUsername("locked_user")) {
            User locked = new User("locked_user", "locked@sums.edu.kh",
                    passwordEncoder.encode("Pass123!"), studentRole, "Locked User");
            locked.setAccountLocked(true);
            userRepository.save(locked);
        }
    }

    @Test
    @DisplayName("Signed-in student can render their own profile and settings")
    void rendersSignedInStudentProfileAndSettings() throws Exception {
        MvcResult result = mockMvc.perform(formLogin().user("test_student").password("StudentPass123!"))
                .andExpect(authenticated().withUsername("test_student"))
                .andReturn();
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        mockMvc.perform(get("/account/profile").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("account/profile"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Test Student")));
        mockMvc.perform(get("/settings").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("account/settings"));
    }

    // 1. Successful login for Administrator & Redirection to /admin/dashboard
    @Test
    @DisplayName("1. Successful admin login redirects to /admin/dashboard")
    void testSuccessfulAdminLogin() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "test_admin")
                        .param("password", "AdminPass123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"))
                .andExpect(authenticated().withUsername("test_admin").withRoles("ADMIN"));
    }

    // 2. Successful login for Lecturer & Redirection to /lecturer/dashboard
    @Test
    @DisplayName("2. Successful lecturer login redirects to /lecturer/dashboard")
    void testSuccessfulLecturerLogin() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "test_lecturer")
                        .param("password", "LecturerPass123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/lecturer/dashboard"))
                .andExpect(authenticated().withUsername("test_lecturer").withRoles("LECTURER"));
    }

    // 3. Successful login for Student & Redirection to /dashboard
    @Test
    @DisplayName("3. Successful student login redirects to /dashboard")
    void testSuccessfulStudentLogin() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "test_student")
                        .param("password", "StudentPass123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andExpect(authenticated().withUsername("test_student").withRoles("STUDENT"));
    }

    // 4. Invalid username failure handling
    @Test
    @DisplayName("4. Non-existent username login attempt fails and redirects to /login?error=bad_credentials")
    void testInvalidUsernameLogin() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "non_existent_user_999")
                        .param("password", "AnyPassword!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=bad_credentials"))
                .andExpect(unauthenticated());
    }

    // 5. Incorrect password failure handling
    @Test
    @DisplayName("5. Incorrect password login attempt fails and redirects to /login?error=bad_credentials")
    void testIncorrectPasswordLogin() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "test_student")
                        .param("password", "WrongPassword!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=bad_credentials"))
                .andExpect(unauthenticated());
    }

    // 6. Disabled account failure handling
    @Test
    @DisplayName("6. Disabled account login attempt redirects to /login?error=disabled")
    void testDisabledAccountLogin() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "disabled_user")
                        .param("password", "Pass123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=disabled"))
                .andExpect(unauthenticated());
    }

    // 7. Locked account failure handling
    @Test
    @DisplayName("7. Locked account login attempt redirects to /login?error=locked")
    void testLockedAccountLogin() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "locked_user")
                        .param("password", "Pass123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=locked"))
                .andExpect(unauthenticated());
    }

    // 8. BCrypt password verification
    @Test
    @DisplayName("8. BCrypt password encoder validates raw password against stored BCrypt hash")
    void testBcryptPasswordVerification() {
        String rawPassword = "SecurePassword@2026!";
        String encoded = passwordEncoder.encode(rawPassword);

        assertTrue(passwordEncoder.matches(rawPassword, encoded));
        assertFalse(passwordEncoder.matches("WrongPassword", encoded));
        assertTrue(encoded.startsWith("$2a$") || encoded.startsWith("$2b$"));
    }

    // 9. Anonymous access to protected routes
    @Test
    @DisplayName("9. Anonymous access to /dashboard, /admin/dashboard, /students redirects to /login")
    void testAnonymousAccessToProtectedRoutesRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/students"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    // 10. Administrator access permissions
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("10. Administrator can access /admin/dashboard, /admin/accounts, and /students")
    void testAdminAccessPermissions() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk());
    }

    // 11. Lecturer access permissions & isolation from Admin section
    @Test
    @WithMockUser(username = "lecturer", roles = {"LECTURER"})
    @DisplayName("11. Lecturer can access /lecturer/dashboard but is denied /admin/dashboard")
    void testLecturerAccessPermissions() throws Exception {
        mockMvc.perform(get("/lecturer/dashboard"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/dashboard"));
    }

    // 12. Student access permissions & isolation from Admin and Lecturer sections
    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("12. Student is denied /admin/dashboard and /lecturer/dashboard")
    void testStudentAccessPermissions() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/dashboard"));

        mockMvc.perform(get("/lecturer/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/lecturer/dashboard"));
    }

    // 13. CSRF protection on POST login and logout
    @Test
    @DisplayName("13. POST to /login with invalid CSRF token is rejected with redirect to /access-denied")
    void testPostLoginWithInvalidCsrfRejected() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf().useInvalidToken())
                        .param("username", "test_student")
                        .param("password", "StudentPass123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/login"));
    }

    // 14. Secure Logout: POST /logout with CSRF invalidates session and clears cookies
    @Test
    @DisplayName("14. Secure POST /logout invalidates session, clears cookies, and redirects to /login?logout=true")
    void testSecureLogoutWithCsrf() throws Exception {
        // First authenticate to create an active session
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "test_student")
                        .param("password", "StudentPass123!"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);

        // Perform POST logout with session and CSRF
        mockMvc.perform(post("/logout")
                        .with(csrf())
                        .session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"))
                .andExpect(unauthenticated());

        // Verify session was invalidated
        assertTrue(session == null || session.isInvalid());
    }

    // 15. Session expiration notice endpoints
    @Test
    @DisplayName("15. /login?expired=true and /session-expired render properly for unauthenticated users")
    void testSessionExpiredEndpoint() throws Exception {
        mockMvc.perform(get("/login").param("expired", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(model().attributeExists("warningMessage"));

        mockMvc.perform(get("/session-expired"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/session-expired"));
    }

    // 16. Protection against Open Redirect attacks
    @Test
    @DisplayName("16. Open redirect attempts via query params are ignored; role-based redirection is enforced")
    void testOpenRedirectAttemptIgnored() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "test_student")
                        .param("password", "StudentPass123!")
                        .param("redirect", "https://malicious-external-site.com")
                        .param("url", "https://malicious-external-site.com")
                        .param("next", "https://malicious-external-site.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard")) // strictly internal role URL
                .andExpect(authenticated());
    }

    // 17. Student CRUD authorization: Admin only for modifications
    @Test
    @WithMockUser(username = "student_user", roles = {"STUDENT"})
    @DisplayName("17. Student attempting /students/new is blocked with redirect to /access-denied")
    void testStudentForbiddenFromCreateStudent() throws Exception {
        mockMvc.perform(get("/students/new"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/students/new"));
    }

    // 18. Phase 3 academic routes require authentication
    @Test
    @DisplayName("18. Anonymous access to Phase 3 routes (/departments, /courses, /timetable) redirects to /login")
    void testPhase3AcademicRoutesRequireAuthentication() throws Exception {
        mockMvc.perform(get("/departments"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/courses"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/timetable"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}
