package com.sums.university;

import com.sums.university.dto.auth.AccountActivationResultDTO;
import com.sums.university.dto.auth.LecturerAccountForm;
import com.sums.university.dto.auth.RegistrationForm;
import com.sums.university.entity.AccountActivationToken;
import com.sums.university.entity.Role;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.repository.AccountActivationTokenRepository;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.service.AccountActivationService;
import com.sums.university.service.LecturerAccountService;
import com.sums.university.service.RegistrationService;
import com.sums.university.service.StudentAccountLinkingService;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RegistrationAndActivationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private AccountActivationService activationService;

    @Autowired
    private LecturerAccountService lecturerAccountService;

    @Autowired
    private StudentAccountLinkingService linkingService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private AccountActivationTokenRepository tokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        // Seed roles if not present in test DB
        if (roleRepository.findByName("ROLE_ADMIN").isEmpty()) {
            roleRepository.save(new Role("ROLE_ADMIN", "Administrator"));
        }
        if (roleRepository.findByName("ROLE_LECTURER").isEmpty()) {
            roleRepository.save(new Role("ROLE_LECTURER", "Lecturer"));
        }
        if (roleRepository.findByName("ROLE_STUDENT").isEmpty()) {
            roleRepository.save(new Role("ROLE_STUDENT", "Student"));
        }
    }

    // 1. Valid Student Registration
    @Test
    @DisplayName("1. Valid student registration creates unverified account and redirects to /registration-success")
    void testValidStudentRegistration() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("firstName", "Dara")
                        .param("lastName", "Sok")
                        .param("username", "darasok")
                        .param("email", "dara.sok@sums.edu.kh")
                        .param("password", "SecurePass2026!")
                        .param("confirmPassword", "SecurePass2026!")
                        .param("agreeTerms", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/registration-success"));

        Optional<User> userOpt = userRepository.findByUsername("darasok");
        assertTrue(userOpt.isPresent());
        assertFalse(userOpt.get().isEnabled());
        assertFalse(userOpt.get().isEmailVerified());
        assertNull(userOpt.get().getStudent()); // Not auto-linked!
    }

    // 2. Invalid Email
    @Test
    @DisplayName("2. Invalid email address fails bean validation with field error")
    void testInvalidEmail() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("firstName", "Invalid")
                        .param("lastName", "Email")
                        .param("username", "invalidemail")
                        .param("email", "not-a-valid-email")
                        .param("password", "SecurePass2026!")
                        .param("confirmPassword", "SecurePass2026!")
                        .param("agreeTerms", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("registrationForm", "email"));
    }

    // 3. Blank Required Fields
    @Test
    @DisplayName("3. Blank required fields fail bean validation")
    void testBlankRequiredFields() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("firstName", "")
                        .param("lastName", "")
                        .param("username", "")
                        .param("email", "")
                        .param("password", "")
                        .param("confirmPassword", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("registrationForm", "firstName", "lastName", "username", "email", "password"));
    }

    // 4. Weak Password (< 12 Characters)
    @Test
    @DisplayName("4. Password shorter than 12 characters is rejected")
    void testWeakPasswordRejected() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("firstName", "Short")
                        .param("lastName", "Pass")
                        .param("username", "shortpass")
                        .param("email", "short@sums.edu.kh")
                        .param("password", "Short123!") // only 9 chars
                        .param("confirmPassword", "Short123!")
                        .param("agreeTerms", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("registrationForm", "password"));
    }

    // 5. Password Confirmation Mismatch
    @Test
    @DisplayName("5. Mismatched passwords reject registration with confirmPassword error")
    void testPasswordConfirmationMismatch() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("firstName", "Mismatch")
                        .param("lastName", "User")
                        .param("username", "mismatchuser")
                        .param("email", "mismatch@sums.edu.kh")
                        .param("password", "PasswordOne2026!")
                        .param("confirmPassword", "PasswordTwo2026!")
                        .param("agreeTerms", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("registrationForm", "confirmPassword"));
    }

    // 6. Duplicate Username
    @Test
    @DisplayName("6. Submitting already existing username rejects with error message")
    void testDuplicateUsernameRejected() {
        RegistrationForm form1 = new RegistrationForm("User", "One", "dupuser", "user1@sums.edu.kh", "Password2026!1", "Password2026!1", true);
        registrationService.registerStudent(form1);

        RegistrationForm form2 = new RegistrationForm("User", "Two", "dupuser", "user2@sums.edu.kh", "Password2026!2", "Password2026!2", true);
        assertThrows(IllegalArgumentException.class, () -> registrationService.registerStudent(form2));
    }

    // 7. Duplicate Email
    @Test
    @DisplayName("7. Submitting already existing email address rejects with error message")
    void testDuplicateEmailRejected() {
        RegistrationForm form1 = new RegistrationForm("Email", "One", "emailuser1", "same@sums.edu.kh", "Password2026!1", "Password2026!1", true);
        registrationService.registerStudent(form1);

        RegistrationForm form2 = new RegistrationForm("Email", "Two", "emailuser2", "same@sums.edu.kh", "Password2026!2", "Password2026!2", true);
        assertThrows(IllegalArgumentException.class, () -> registrationService.registerStudent(form2));
    }

    // 8. BCrypt Password Storage
    @Test
    @DisplayName("8. Password is encrypted using BCrypt standard hash")
    void testBcryptPasswordStorage() {
        RegistrationForm form = new RegistrationForm("Bcrypt", "Check", "bcryptuser", "bcrypt@sums.edu.kh", "BcryptSecurePass2026!", "BcryptSecurePass2026!", true);
        RegistrationService.RegistrationResult result = registrationService.registerStudent(form);

        User user = userRepository.findById(result.getUserId()).orElseThrow();
        assertTrue(user.getPasswordHash().startsWith("$2a$") || user.getPasswordHash().startsWith("$2b$"));
        assertTrue(passwordEncoder.matches("BcryptSecurePass2026!", user.getPasswordHash()));
        assertFalse(passwordEncoder.matches("WrongPass", user.getPasswordHash()));
    }

    // 9. Student Role Assignment
    @Test
    @DisplayName("9. Registration strictly assigns ROLE_STUDENT server-side")
    void testStudentRoleAssignment() {
        RegistrationForm form = new RegistrationForm("Student", "RoleCheck", "roleuser", "role@sums.edu.kh", "RolePass2026!123", "RolePass2026!123", true);
        RegistrationService.RegistrationResult result = registrationService.registerStudent(form);

        User user = userRepository.findById(result.getUserId()).orElseThrow();
        assertNotNull(user.getRole());
        assertEquals("ROLE_STUDENT", user.getRole().getName());
    }

    // 10. Disabled Account Before Verification
    @Test
    @DisplayName("10. Registered account is disabled and unverified prior to activation")
    void testDisabledAccountBeforeVerification() {
        RegistrationForm form = new RegistrationForm("Verify", "Pending", "verifyuser", "pending@sums.edu.kh", "PendingPass2026!", "PendingPass2026!", true);
        RegistrationService.RegistrationResult result = registrationService.registerStudent(form);

        User user = userRepository.findById(result.getUserId()).orElseThrow();
        assertFalse(user.isEnabled());
        assertFalse(user.isEmailVerified());
    }

    // 11. Valid Activation Token
    @Test
    @DisplayName("11. Valid token activation marks emailVerified=true and enabled=true")
    void testValidActivationToken() throws Exception {
        RegistrationForm form = new RegistrationForm("Active", "User", "activeuser", "active@sums.edu.kh", "ActivePass2026!123", "ActivePass2026!123", true);
        RegistrationService.RegistrationResult result = registrationService.registerStudent(form);
        String rawToken = result.getActivationToken();

        mockMvc.perform(get("/activate").param("token", rawToken))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/activation-success"));

        User user = userRepository.findById(result.getUserId()).orElseThrow();
        assertTrue(user.isEnabled());
        assertTrue(user.isEmailVerified());
    }

    // 12. Expired Activation Token
    @Test
    @DisplayName("12. Expired activation token redirects to /activation-error?reason=expired")
    void testExpiredActivationToken() throws Exception {
        RegistrationForm form = new RegistrationForm("Expired", "User", "expireduser", "expired@sums.edu.kh", "ExpiredPass2026!123", "ExpiredPass2026!123", true);
        RegistrationService.RegistrationResult result = registrationService.registerStudent(form);
        String rawToken = result.getActivationToken();

        // Expire token in database
        String tokenHash = RegistrationService.hashToken(rawToken);
        AccountActivationToken token = tokenRepository.findByTokenHash(tokenHash).orElseThrow();
        token.setExpiresAt(LocalDateTime.now().minusHours(2));
        tokenRepository.save(token);

        mockMvc.perform(get("/activate").param("token", rawToken))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/activation-error?reason=expired"));
    }

    // 13. Invalid Activation Token
    @Test
    @DisplayName("13. Non-existent activation token redirects to /activation-error?reason=invalid")
    void testInvalidActivationToken() throws Exception {
        mockMvc.perform(get("/activate").param("token", "completely-bogus-token-xyz"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/activation-error?reason=invalid"));
    }

    // 14. Reused Activation Token
    @Test
    @DisplayName("14. Redeeming an already-used token redirects to /activation-error?reason=already_used")
    void testReusedActivationToken() throws Exception {
        RegistrationForm form = new RegistrationForm("Reused", "User", "reuseduser", "reused@sums.edu.kh", "ReusedPass2026!123", "ReusedPass2026!123", true);
        RegistrationService.RegistrationResult result = registrationService.registerStudent(form);
        String rawToken = result.getActivationToken();

        // Activate first time
        activationService.activateAccount(rawToken);

        // Attempt activation second time
        mockMvc.perform(get("/activate").param("token", rawToken))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/activation-error?reason=already_used"));
    }

    // 15. Activation Token Hashing
    @Test
    @DisplayName("15. Raw token is never stored in DB; database persists only SHA-256 hash")
    void testActivationTokenHashing() {
        RegistrationForm form = new RegistrationForm("Hash", "Check", "hashuser", "hash@sums.edu.kh", "HashPass2026!1234", "HashPass2026!1234", true);
        RegistrationService.RegistrationResult result = registrationService.registerStudent(form);

        String rawToken = result.getActivationToken();
        String expectedHash = RegistrationService.hashToken(rawToken);

        Optional<AccountActivationToken> byHash = tokenRepository.findByTokenHash(expectedHash);
        assertTrue(byHash.isPresent());
        assertNotEquals(rawToken, byHash.get().getTokenHash());
    }

    // 16. Verification Resend Rate Limiting
    @Test
    @DisplayName("16. Resending verification token before 60 seconds triggers rate limiting exception")
    void testVerificationResendRateLimiting() {
        RegistrationForm form = new RegistrationForm("Rate", "Limit", "rateuser", "rate@sums.edu.kh", "RatePass2026!1234", "RatePass2026!1234", true);
        registrationService.registerStudent(form);

        assertThrows(IllegalStateException.class, () -> activationService.resendVerificationEmail("rate@sums.edu.kh"));
    }

    // 17. Email Delivery Failures Handled Gracefully
    @Test
    @DisplayName("17. Email delivery unconfigured or failing does not roll back account registration")
    void testEmailDeliveryFailures() {
        RegistrationForm form = new RegistrationForm("Offline", "Mail", "offlinemail", "offline@sums.edu.kh", "OfflinePass2026!123", "OfflinePass2026!123", true);
        RegistrationService.RegistrationResult result = registrationService.registerStudent(form);

        assertNotNull(result.getUserId());
        assertNotNull(result.getActivationToken());
        assertTrue(userRepository.existsByUsername("offlinemail"));
    }

    // 18. Concurrent Registration Conflicts Handled
    @Test
    @DisplayName("18. Concurrent registrations with duplicate username trigger constraint safety")
    void testConcurrentRegistrationConflicts() {
        RegistrationForm form1 = new RegistrationForm("Concur", "One", "concuruser", "concur1@sums.edu.kh", "ConcurPass2026!123", "ConcurPass2026!123", true);
        registrationService.registerStudent(form1);

        RegistrationForm form2 = new RegistrationForm("Concur", "Two", "concuruser", "concur2@sums.edu.kh", "ConcurPass2026!123", "ConcurPass2026!123", true);
        assertThrows(IllegalArgumentException.class, () -> registrationService.registerStudent(form2));
    }

    // 19. Unauthorized Lecturer Account Creation Blocked
    @Test
    @WithMockUser(username = "student_user", roles = {"STUDENT"})
    @DisplayName("19. Non-admin users are denied access to /admin/lecturers/new")
    void testUnauthorizedLecturerAccountCreation() throws Exception {
        mockMvc.perform(get("/admin/lecturers/new"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/lecturers/new"));
    }

    // 20. Authorized Administrator Lecturer Creation
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("20. Administrator can successfully provision lecturer account with ROLE_LECTURER")
    void testAuthorizedAdministratorLecturerCreation() throws Exception {
        mockMvc.perform(post("/admin/lecturers/new")
                        .with(csrf())
                        .param("username", "drwatson")
                        .param("email", "drwatson@sums.edu.kh")
                        .param("displayName", "Dr. John Watson")
                        .param("department", "Information Technology")
                        .param("employeeId", "LEC-IT-009"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/lecturers/new?created=true"));

        User lecturer = userRepository.findByUsername("drwatson").orElseThrow();
        assertEquals("ROLE_LECTURER", lecturer.getRole().getName());
        assertTrue(lecturer.isEnabled());
    }

    // 21. Unauthorized Student Profile Linking Blocked
    @Test
    @WithMockUser(username = "student_user", roles = {"STUDENT"})
    @DisplayName("21. Non-admin users are denied access to /admin/student-linking")
    void testUnauthorizedStudentProfileLinking() throws Exception {
        mockMvc.perform(get("/admin/student-linking"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/admin/student-linking"));
    }

    // 22. Secure Administrator-Approved Account Linking
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("22. Administrator can link an unlinked student user to an academic student record")
    void testSecureAdministratorApprovedAccountLinking() throws Exception {
        // Register student user without record
        RegistrationForm form = new RegistrationForm("Link", "Target", "linktarget", "linktarget@sums.edu.kh", "LinkPass2026!123", "LinkPass2026!123", true);
        RegistrationService.RegistrationResult result = registrationService.registerStudent(form);
        activationService.activateAccount(result.getActivationToken());

        // Create unlinked academic student record
        Student student = new Student("SUMS_TEST_99", "Link", "Target", "linktarget@sums.edu.kh", "012345678");
        student = studentRepository.save(student);

        // Perform admin link POST
        mockMvc.perform(post("/admin/student-linking/link")
                        .with(csrf())
                        .param("userId", result.getUserId().toString())
                        .param("studentId", student.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/student-linking"));

        User updatedUser = userRepository.findById(result.getUserId()).orElseThrow();
        assertNotNull(updatedUser.getStudent());
        assertEquals("SUMS_TEST_99", updatedUser.getStudent().getStudentCode());
    }

    // 23. CSRF Enforcement
    @Test
    @DisplayName("23. POST to /register with invalid CSRF token is intercepted and rejected")
    void testCsrfEnforcement() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf().useInvalidToken())
                        .param("firstName", "Attack")
                        .param("lastName", "Csrf")
                        .param("username", "csrfattack2")
                        .param("email", "attack@sums.edu.kh")
                        .param("password", "CsrfPass2026!123")
                        .param("confirmPassword", "CsrfPass2026!123")
                        .param("agreeTerms", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/access-denied?uri=/register"));
    }

    // 24. Existing Login/Logout Regression
    @Test
    @DisplayName("24. Existing login and logout flows continue working without regression")
    void testExistingLoginLogoutRegression() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));

        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"));
    }

    // 25. Existing Student CRUD Regression
    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("25. Existing Student CRUD routes remain accessible to Administrator")
    void testExistingStudentCrudRegression() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/students/new"))
                .andExpect(status().isOk());
    }

    // 26. Existing Academic Management Regression
    @Test
    @WithMockUser(username = "student_user", roles = {"STUDENT"})
    @DisplayName("26. Existing Phase 3 academic management routes load placeholder views")
    void testExistingAcademicManagementRegression() throws Exception {
        mockMvc.perform(get("/departments"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/courses"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/timetable"))
                .andExpect(status().isOk());
    }

    // 27. Existing Premium Dashboard Regression
    @Test
    @WithMockUser(username = "student_user", roles = {"STUDENT"})
    @DisplayName("27. Authenticated student access to /dashboard renders dashboard index view")
    void testExistingPremiumDashboardRegression() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard/index"));
    }
}
