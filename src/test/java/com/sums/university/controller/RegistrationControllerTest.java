package com.sums.university.controller;

import com.sums.university.entity.Role;
import com.sums.university.entity.User;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.support.SecurityTestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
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
class RegistrationControllerTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        roleRepository.findByName(SecurityTestFixtures.ROLE_STUDENT).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_STUDENT);
            return roleRepository.save(r);
        });
    }

    @Test
    @DisplayName("1. GET /register loads registration form view")
    void testRegisterPageLoads() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeExists("registrationForm"));
    }

    @Test
    @DisplayName("2. POST /register with valid student data creates unverified account and redirects to success")
    void testValidStudentRegistration() throws Exception {
        mockMvc.perform(post("/register")
                .with(csrf())
                .param("username", "valid_student_reg")
                .param("email", "reg_student@agu.edu.kh")
                .param("password", "SecurePass123!")
                .param("confirmPassword", "SecurePass123!")
                .param("displayName", "Register Test Student")
                .param("agreeTerms", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/registration-success"))
                .andExpect(flash().attributeExists("registeredUsername"));

        Optional<User> userOpt = userRepository.findByUsernameOrEmail("valid_student_reg");
        assertTrue(userOpt.isPresent());
        User user = userOpt.get();
        assertEquals("ROLE_STUDENT", user.getRole().getName());
        assertFalse(user.isEmailVerified(), "New self-registered account must be unverified initially");
        assertFalse(user.isEnabled(), "New self-registered account must be disabled until email verified");
    }

    @Test
    @DisplayName("3. Registration fails if password confirmation does not match")
    void testPasswordMismatchRegistration() throws Exception {
        mockMvc.perform(post("/register")
                .with(csrf())
                .param("username", "mismatch_user")
                .param("email", "mismatch@agu.edu.kh")
                .param("password", "Pass12345!")
                .param("confirmPassword", "DifferentPass123!")
                .param("displayName", "Mismatch User")
                .param("agreeTerms", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().hasErrors());

        assertFalse(userRepository.existsByUsername("mismatch_user"));
    }

    @Test
    @DisplayName("4. Registration fails if terms of service are not accepted")
    void testDisagreeTermsRegistration() throws Exception {
        mockMvc.perform(post("/register")
                .with(csrf())
                .param("username", "no_terms_user")
                .param("email", "noterms@agu.edu.kh")
                .param("password", "SecurePass123!")
                .param("confirmPassword", "SecurePass123!")
                .param("displayName", "No Terms User")
                .param("agreeTerms", "false"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().hasErrors());
    }
}
