package com.sums.university.controller;

import com.sums.university.dto.auth.PasswordResetForm;
import com.sums.university.dto.auth.PasswordResetRequestForm;
import com.sums.university.dto.auth.RegistrationForm;
import com.sums.university.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "logout", required = false) String logout,
                            @RequestParam(value = "activated", required = false) String activated,
                            @RequestParam(value = "reset", required = false) String reset,
                            @RequestParam(value = "registered", required = false) String registered,
                            @RequestParam(value = "expired", required = false) String expired,
                            jakarta.servlet.http.HttpServletRequest request,
                            Model model) {
        if (error != null) {
            if ("disabled".equalsIgnoreCase(error)) {
                model.addAttribute("errorMessage", "Your account is deactivated or pending verification. Please contact your campus administrator.");
            } else if ("locked".equalsIgnoreCase(error)) {
                model.addAttribute("errorMessage", "Your account has been locked due to security policy. Please contact IT support.");
            } else {
                model.addAttribute("errorMessage", "Invalid username/email or password. Please verify and try again.");
            }
        }

        if (expired != null) {
            model.addAttribute("warningMessage", "Your session has expired due to inactivity. Please sign in again to continue.");
        }
        if (logout != null) {
            model.addAttribute("successMessage", "You have been logged out securely. All active credentials have been cleared.");
        }
        if (activated != null) {
            model.addAttribute("successMessage", "Account successfully activated! You may now sign in.");
        }
        if (reset != null) {
            model.addAttribute("successMessage", "Password has been reset successfully! Please sign in with your new password.");
        }
        if (registered != null) {
            model.addAttribute("successMessage", "Registration submitted! Please activate your account.");
        }

        // Restore attempted username if present
        Object attemptedUser = request.getSession().getAttribute(com.sums.university.security.CustomAuthenticationFailureHandler.LAST_USERNAME_KEY);
        if (attemptedUser != null) {
            model.addAttribute("attemptedUsername", attemptedUser.toString());
            request.getSession().removeAttribute(com.sums.university.security.CustomAuthenticationFailureHandler.LAST_USERNAME_KEY);
        }

        return "auth/login";
    }

    @GetMapping("/session-expired")
    public String sessionExpired(Model model) {
        return "auth/session-expired";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage(Model model) {
        if (!model.containsAttribute("passwordResetRequestForm")) {
            model.addAttribute("passwordResetRequestForm", new PasswordResetRequestForm());
        }
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@Valid @ModelAttribute("passwordResetRequestForm") PasswordResetRequestForm form,
                                        BindingResult bindingResult,
                                        Model model) {
        if (bindingResult.hasErrors()) {
            return "auth/forgot-password";
        }

        Optional<String> tokenOpt = authService.createPasswordResetRequest(form.getIdentifier());

        model.addAttribute("submitted", true);
        model.addAttribute("successMessage",
                "If an account exists with that identifier, password reset instructions and a secure token have been generated.");

        // Reset links are delivered out of band; never expose credentials in this response.

        return "auth/forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(@RequestParam(value = "token", required = false) String token,
                                    Model model) {
        if (token == null || !authService.isResetTokenValid(token)) {
            model.addAttribute("errorMessage", "The password reset link is invalid or has expired. Please request a new one.");
            return "auth/reset-password";
        }

        PasswordResetForm form = new PasswordResetForm(token);
        model.addAttribute("passwordResetForm", form);
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(@Valid @ModelAttribute("passwordResetForm") PasswordResetForm form,
                                       BindingResult bindingResult,
                                       Model model,
                                       RedirectAttributes redirectAttributes) {
        if (!form.getNewPassword().equals(form.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "error.passwordResetForm", "Passwords do not match");
        }

        if (bindingResult.hasErrors()) {
            return "auth/reset-password";
        }

        try {
            boolean success = authService.resetPassword(form.getToken(), form.getNewPassword(), form.getConfirmPassword());
            if (success) {
                redirectAttributes.addFlashAttribute("successMessage", "Password has been successfully reset. Please log in.");
                return "redirect:/login?reset=true";
            } else {
                model.addAttribute("errorMessage", "The reset token is invalid or has already been used.");
                return "auth/reset-password";
            }
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/reset-password";
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied(@RequestParam(value = "uri", required = false) String uri,
                               HttpServletResponse response,
                               Model model) {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        model.addAttribute("deniedUri", uri);
        return "auth/access-denied";
    }
}
