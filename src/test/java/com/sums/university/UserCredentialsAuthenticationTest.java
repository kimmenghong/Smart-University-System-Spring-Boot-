package com.sums.university;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class UserCredentialsAuthenticationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @DisplayName("1. Administrator logs in with Admin / admin123 and redirects to /admin/dashboard")
    void testAdminLoginWithAdmin123() throws Exception {
        mockMvc.perform(formLogin("/login").user("Admin").password("admin123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));

        // Case-insensitive username check
        mockMvc.perform(formLogin("/login").user("admin").password("admin123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    @DisplayName("2. Lecturer logs in with Lecturer / lecturer123 and redirects to /lecturer/dashboard")
    void testLecturerLoginWithLecturer123() throws Exception {
        mockMvc.perform(formLogin("/login").user("Lecturer").password("lecturer123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/lecturer/dashboard"));

        // Case-insensitive username check
        mockMvc.perform(formLogin("/login").user("lecturer").password("lecturer123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/lecturer/dashboard"));
    }

    @Test
    @DisplayName("3. Student logs in with Meng Hong / menghong123 and redirects to /dashboard")
    void testStudentLoginWithMenghong123() throws Exception {
        mockMvc.perform(formLogin("/login").user("Meng Hong").password("menghong123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        // Space-stripped / username check
        mockMvc.perform(formLogin("/login").user("menghong").password("menghong123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    @DisplayName("4. Invalid password is rejected and redirects to /login?error=bad_credentials")
    void testInvalidPasswordRejected() throws Exception {
        mockMvc.perform(formLogin("/login").user("Admin").password("wrongPassword"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=bad_credentials"));

        mockMvc.perform(formLogin("/login").user("Meng Hong").password("wrongPassword"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=bad_credentials"));
    }
}
