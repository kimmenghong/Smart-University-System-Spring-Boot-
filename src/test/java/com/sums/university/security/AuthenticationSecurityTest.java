package com.sums.university.security;

import com.sums.university.entity.Role;
import com.sums.university.entity.User;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.support.SecurityTestFixtures;
import com.sums.university.support.TestDataFactory;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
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
class AuthenticationSecurityTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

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
    @DisplayName("1. Successful authentication with valid Admin credentials")
    void testValidAdminLogin() throws Exception {
        userRepository.save(TestDataFactory.createActiveUser("sec_admin", "sec_admin@agu.edu.kh", "admin123", adminRole, passwordEncoder));

        mockMvc.perform(formLogin("/login").user("sec_admin").password("admin123"))
                .andExpect(authenticated().withUsername("sec_admin").withRoles("ADMIN"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    @DisplayName("2. Authentication fails with unknown username")
    void testUnknownUsernameLogin() throws Exception {
        mockMvc.perform(formLogin("/login").user("nonexistent_user_999").password("any_password"))
                .andExpect(unauthenticated())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=bad_credentials"));
    }

    @Test
    @DisplayName("3. Authentication fails with incorrect password")
    void testIncorrectPasswordLogin() throws Exception {
        userRepository.save(TestDataFactory.createActiveUser("sec_user1", "sec_user1@agu.edu.kh", "correctPass123", studentRole, passwordEncoder));

        mockMvc.perform(formLogin("/login").user("sec_user1").password("wrongPassword123"))
                .andExpect(unauthenticated())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=bad_credentials"));
    }

    @Test
    @DisplayName("4. Authentication fails with blank credentials")
    void testBlankCredentialsLogin() throws Exception {
        mockMvc.perform(formLogin("/login").user("").password(""))
                .andExpect(unauthenticated())
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("5. Authentication fails for disabled account")
    void testDisabledAccountLogin() throws Exception {
        userRepository.save(TestDataFactory.createDisabledUser("sec_disabled", "disabled@agu.edu.kh", "pass123", studentRole, passwordEncoder));

        mockMvc.perform(formLogin("/login").user("sec_disabled").password("pass123"))
                .andExpect(unauthenticated())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=disabled"));
    }

    @Test
    @DisplayName("6. Authentication fails for locked account")
    void testLockedAccountLogin() throws Exception {
        userRepository.save(TestDataFactory.createLockedUser("sec_locked", "locked@agu.edu.kh", "pass123", studentRole, passwordEncoder));

        mockMvc.perform(formLogin("/login").user("sec_locked").password("pass123"))
                .andExpect(unauthenticated())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=locked"));
    }

    @Test
    @DisplayName("7. Authentication fails for unverified account")
    void testUnverifiedAccountLogin() throws Exception {
        userRepository.save(TestDataFactory.createUnverifiedUser("sec_unverified", "unverified@agu.edu.kh", "pass123", studentRole, passwordEncoder));

        mockMvc.perform(formLogin("/login").user("sec_unverified").password("pass123"))
                .andExpect(unauthenticated())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=disabled"));
    }

    @Test
    @DisplayName("8. Role-based redirect sends Lecturer to /lecturer/dashboard")
    void testLecturerLoginRedirect() throws Exception {
        userRepository.save(TestDataFactory.createActiveUser("sec_lecturer", "lecturer@agu.edu.kh", "lecturer123", lecturerRole, passwordEncoder));

        mockMvc.perform(formLogin("/login").user("sec_lecturer").password("lecturer123"))
                .andExpect(authenticated().withRoles("LECTURER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/lecturer/dashboard"));
    }

    @Test
    @DisplayName("9. Role-based redirect sends Student to /dashboard")
    void testStudentLoginRedirect() throws Exception {
        userRepository.save(TestDataFactory.createActiveUser("sec_student", "student@agu.edu.kh", "menghong123", studentRole, passwordEncoder));

        mockMvc.perform(formLogin("/login").user("sec_student").password("menghong123"))
                .andExpect(authenticated().withRoles("STUDENT"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    @DisplayName("10. Secure logout invalidates session and redirects to /login?logout=true")
    void testSecureLogout() throws Exception {
        userRepository.save(TestDataFactory.createActiveUser("sec_logout_user", "logout@agu.edu.kh", "pass123", studentRole, passwordEncoder));

        MvcResult loginResult = mockMvc.perform(formLogin("/login").user("sec_logout_user").password("pass123"))
                .andExpect(authenticated())
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertFalse(session.isInvalid());

        mockMvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"));

        assertTrue(session.isInvalid());
    }

    @Test
    @DisplayName("11. Access to protected dashboard after logout redirects to login")
    void testProtectedAccessAfterLogout() throws Exception {
        MockHttpSession invalidSession = new MockHttpSession();
        invalidSession.invalidate();

        mockMvc.perform(get("/dashboard").session(invalidSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("12. Public AGU homepage is accessible without authentication")
    void testPublicAguHomepageAccessible() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/home"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Aurelia Global University")));
    }

    @Test
    @DisplayName("13. Unauthenticated access to admin dashboard redirects to /login")
    void testUnauthenticatedAccessAdminDashboardRedirects() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("14. Unauthenticated access to lecturer dashboard redirects to /login")
    void testUnauthenticatedAccessLecturerDashboardRedirects() throws Exception {
        mockMvc.perform(get("/lecturer/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("15. BCrypt password verification succeeds for encoded passwords")
    void testBcryptPasswordVerification() {
        String rawPassword = "complexPassword!2026";
        String encoded = passwordEncoder.encode(rawPassword);

        assertTrue(passwordEncoder.matches(rawPassword, encoded));
        assertFalse(passwordEncoder.matches("wrongPassword", encoded));
    }
}
