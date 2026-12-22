package com.sums.university;

import com.sums.university.controller.AuthController;
import com.sums.university.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AuthController controller = new AuthController(authService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("1. GET /login renders login view")
    void testLoginPage() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    @Test
    @DisplayName("2. GET /login with error param adds errorMessage to model")
    void testLoginPageWithError() throws Exception {
        mockMvc.perform(get("/login").param("error", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(model().attributeExists("errorMessage"));
    }

    @Test
    @DisplayName("3. GET /session-expired renders session-expired view")
    void testSessionExpiredPage() throws Exception {
        mockMvc.perform(get("/session-expired"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/session-expired"));
    }

    @Test
    @DisplayName("4. GET /login with logout param adds successMessage to model")
    void testLoginPageWithLogout() throws Exception {
        mockMvc.perform(get("/login").param("logout", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(model().attributeExists("successMessage"));
    }

    @Test
    @DisplayName("5. GET /login with expired param adds warningMessage to model")
    void testLoginPageWithExpired() throws Exception {
        mockMvc.perform(get("/login").param("expired", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(model().attributeExists("warningMessage"));
    }

    @Test
    @DisplayName("6. GET /forgot-password renders forgot password view")
    void testForgotPasswordPage() throws Exception {
        mockMvc.perform(get("/forgot-password"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/forgot-password"))
                .andExpect(model().attributeExists("passwordResetRequestForm"));
    }

    @Test
    @DisplayName("7. POST /forgot-password returns generic success response")
    void testForgotPasswordSubmit() throws Exception {
        when(authService.createPasswordResetRequest("menghong"))
                .thenReturn(Optional.of("generated-reset-token"));

        mockMvc.perform(post("/forgot-password")
                        .param("identifier", "menghong"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/forgot-password"))
                .andExpect(model().attribute("submitted", true))
                .andExpect(model().attributeDoesNotExist("demoResetToken"));
    }

    @Test
    @DisplayName("8. GET /reset-password with invalid token shows error view")
    void testResetPasswordInvalidToken() throws Exception {
        when(authService.isResetTokenValid("bad-token")).thenReturn(false);

        mockMvc.perform(get("/reset-password").param("token", "bad-token"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/reset-password"))
                .andExpect(model().attributeExists("errorMessage"));
    }

    @Test
    @DisplayName("9. GET /access-denied sets HTTP 403 status and renders access-denied view")
    void testAccessDenied() throws Exception {
        mockMvc.perform(get("/access-denied").param("uri", "/admin/dashboard"))
                .andExpect(status().isForbidden())
                .andExpect(view().name("auth/access-denied"))
                .andExpect(model().attribute("deniedUri", "/admin/dashboard"));
    }
}
