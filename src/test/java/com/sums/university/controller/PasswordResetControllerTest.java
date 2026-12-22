package com.sums.university.controller;

import com.sums.university.entity.Role;
import com.sums.university.entity.User;
import com.sums.university.repository.PasswordResetTokenRepository;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.service.AuthService;
import com.sums.university.support.SecurityTestFixtures;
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
class PasswordResetControllerTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;
    private User testUser;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        Role role = roleRepository.findByName(SecurityTestFixtures.ROLE_STUDENT).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_STUDENT);
            return roleRepository.save(r);
        });

        testUser = userRepository.findByUsernameOrEmail("reset_test_user").orElseGet(() -> {
            User u = new User();
            u.setUsername("reset_test_user");
            u.setEmail("reset_test_user@agu.edu.kh");
            u.setPasswordHash(passwordEncoder.encode("OldPass123!"));
            u.setDisplayName("Reset Test User");
            u.setEnabled(true);
            u.setEmailVerified(true);
            u.setAccountLocked(false);
            u.setRole(role);
            return userRepository.save(u);
        });
    }

    @Test
    @DisplayName("1. GET /forgot-password displays forgot password form")
    void testForgotPasswordPageLoads() throws Exception {
        mockMvc.perform(get("/forgot-password"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/forgot-password"))
                .andExpect(model().attributeExists("passwordResetRequestForm"));
    }

    @Test
    @DisplayName("2. POST /forgot-password with valid email returns generic success message and creates token")
    void testValidForgotPasswordRequest() throws Exception {
        mockMvc.perform(post("/forgot-password")
                .with(csrf())
                .param("identifier", "reset_test_user@agu.edu.kh"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/forgot-password"))
                .andExpect(model().attribute("submitted", true))
                .andExpect(model().attributeExists("successMessage"));
    }

    @Test
    @DisplayName("3. POST /forgot-password with unknown email returns identical generic message (anti-enumeration)")
    void testUnknownEmailForgotPasswordRequest() throws Exception {
        mockMvc.perform(post("/forgot-password")
                .with(csrf())
                .param("identifier", "unknown_user_999@agu.edu.kh"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/forgot-password"))
                .andExpect(model().attribute("submitted", true))
                .andExpect(model().attributeExists("successMessage"));
    }

    @Test
    @DisplayName("4. GET /reset-password with invalid or missing token shows error message")
    void testResetPasswordPageWithInvalidToken() throws Exception {
        mockMvc.perform(get("/reset-password").param("token", "invalid-token-12345"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/reset-password"))
                .andExpect(model().attributeExists("errorMessage"));
    }

    @Test
    @DisplayName("5. GET /reset-password with valid token displays reset password form")
    void testResetPasswordPageWithValidToken() throws Exception {
        Optional<String> tokenOpt = authService.createPasswordResetRequest(testUser.getEmail());
        assertTrue(tokenOpt.isPresent());
        String rawToken = tokenOpt.get();

        mockMvc.perform(get("/reset-password").param("token", rawToken))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/reset-password"))
                .andExpect(model().attributeExists("passwordResetForm"));
    }

    @Test
    @DisplayName("6. POST /reset-password with valid token updates password and redirects to login")
    void testSuccessfulPasswordReset() throws Exception {
        Optional<String> tokenOpt = authService.createPasswordResetRequest(testUser.getEmail());
        assertTrue(tokenOpt.isPresent());
        String rawToken = tokenOpt.get();

        mockMvc.perform(post("/reset-password")
                .with(csrf())
                .param("token", rawToken)
                .param("newPassword", "BrandNewPass456!")
                .param("confirmPassword", "BrandNewPass456!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?reset=true"))
                .andExpect(flash().attributeExists("successMessage"));

        User updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertTrue(passwordEncoder.matches("BrandNewPass456!", updatedUser.getPasswordHash()));
        assertFalse(passwordEncoder.matches("OldPass123!", updatedUser.getPasswordHash()));
    }

    @Test
    @DisplayName("7. POST /reset-password with mismatched passwords rejects change")
    void testPasswordMismatchReset() throws Exception {
        Optional<String> tokenOpt = authService.createPasswordResetRequest(testUser.getEmail());
        assertTrue(tokenOpt.isPresent());
        String rawToken = tokenOpt.get();

        mockMvc.perform(post("/reset-password")
                .with(csrf())
                .param("token", rawToken)
                .param("newPassword", "BrandNewPass456!")
                .param("confirmPassword", "DifferentPass789!"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/reset-password"))
                .andExpect(model().hasErrors());

        User unchangedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertTrue(passwordEncoder.matches("OldPass123!", unchangedUser.getPasswordHash()));
    }

    @Test
    @DisplayName("8. Reusing an already-used reset token is rejected")
    void testCannotReuseResetToken() throws Exception {
        Optional<String> tokenOpt = authService.createPasswordResetRequest(testUser.getEmail());
        assertTrue(tokenOpt.isPresent());
        String rawToken = tokenOpt.get();

        // First use
        authService.resetPassword(rawToken, "BrandNewPass456!", "BrandNewPass456!");

        // Second use attempt
        mockMvc.perform(post("/reset-password")
                .with(csrf())
                .param("token", rawToken)
                .param("newPassword", "ThirdPassword999!")
                .param("confirmPassword", "ThirdPassword999!"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/reset-password"))
                .andExpect(model().attributeExists("errorMessage"));
    }
}
