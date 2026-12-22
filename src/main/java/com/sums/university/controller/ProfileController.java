package com.sums.university.controller;

import com.sums.university.dto.account.ProfileUpdateForm;
import com.sums.university.dto.auth.ChangePasswordForm;
import com.sums.university.entity.User;
import com.sums.university.security.CustomUserDetails;
import com.sums.university.service.UserAccountService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {

    private final UserAccountService userAccountService;

    public ProfileController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    private CustomUserDetails getCurrentUserDetails() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails cud) {
            return cud;
        }
        return null;
    }

    @GetMapping({"/account/profile", "/profile"})
    public String viewProfile(Model model) {
        CustomUserDetails userDetails = getCurrentUserDetails();
        if (userDetails == null) {
            return "redirect:/login";
        }
        User user = userAccountService.getUserById(userDetails.getId()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("currentUser", userDetails);
        model.addAttribute("activeNav", "profile");

        if (!model.containsAttribute("profileForm")) {
            String phone = (user.getStudent() != null) ? user.getStudent().getPhone() : "";
            model.addAttribute("profileForm", new ProfileUpdateForm(user.getDisplayName(), user.getEmail(), phone));
        }

        return "account/profile";
    }

    @PostMapping({"/account/profile", "/profile"})
    public String updateProfile(@RequestParam(value = "displayName", required = false) String displayName,
                                @RequestParam(value = "email", required = false) String email,
                                @ModelAttribute("profileForm") ProfileUpdateForm profileForm,
                                RedirectAttributes redirectAttributes) {
        CustomUserDetails userDetails = getCurrentUserDetails();
        if (userDetails == null) {
            return "redirect:/login";
        }

        String targetName = (displayName != null && !displayName.isBlank())
                ? displayName
                : (profileForm != null ? profileForm.getDisplayName() : null);

        String targetEmail = (email != null && !email.isBlank())
                ? email
                : (profileForm != null ? profileForm.getEmail() : null);

        try {
            userAccountService.updateProfile(userDetails.getId(), targetName, targetEmail);
            redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/account/profile";
    }

    @GetMapping("/settings")
    public String viewSettings(Model model) {
        CustomUserDetails userDetails = getCurrentUserDetails();
        if (userDetails == null) {
            return "redirect:/login";
        }
        User user = userAccountService.getUserById(userDetails.getId()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("currentUser", userDetails);
        model.addAttribute("activeNav", "settings");
        if (!model.containsAttribute("changePasswordForm")) {
            model.addAttribute("changePasswordForm", new ChangePasswordForm());
        }
        return "account/settings";
    }

    @PostMapping("/change-password")
    public String processChangePassword(@Valid @ModelAttribute("changePasswordForm") ChangePasswordForm form,
                                        BindingResult bindingResult,
                                        RedirectAttributes redirectAttributes,
                                        Model model) {
        CustomUserDetails userDetails = getCurrentUserDetails();
        if (userDetails == null) {
            return "redirect:/login";
        }

        if (!form.getNewPassword().equals(form.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "error.changePasswordForm", "New passwords do not match");
        }

        if (bindingResult.hasErrors()) {
            User user = userAccountService.getUserById(userDetails.getId()).orElse(null);
            if (user == null) {
                return "redirect:/login";
            }
            model.addAttribute("user", user);
            model.addAttribute("currentUser", userDetails);
            model.addAttribute("activeNav", "settings");
            return "account/settings";
        }

        try {
            userAccountService.changePassword(
                    userDetails.getId(),
                    form.getCurrentPassword(),
                    form.getNewPassword(),
                    form.getConfirmPassword()
            );
            redirectAttributes.addFlashAttribute("successMessage", "Password updated successfully.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/settings";
    }
}
