package com.sums.university.controller;

import com.sums.university.dto.auth.RegistrationForm;
import com.sums.university.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("registrationForm")) {
            model.addAttribute("registrationForm", new RegistrationForm());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String processRegistration(@Valid @ModelAttribute("registrationForm") RegistrationForm form,
                                      BindingResult bindingResult,
                                      Model model,
                                      RedirectAttributes redirectAttributes) {
        // Validation: Passwords match
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "error.registrationForm", "Passwords do not match");
        }

        // Validation: Agree to terms
        if (!form.isAgreeTerms()) {
            bindingResult.rejectValue("agreeTerms", "error.registrationForm", "You must accept the Terms of Service and Privacy Policy");
        }

        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            RegistrationService.RegistrationResult result = registrationService.registerStudent(form);

            redirectAttributes.addFlashAttribute("registeredUsername", result.getUsername());
            redirectAttributes.addFlashAttribute("registeredEmail", result.getEmail());
            redirectAttributes.addFlashAttribute("displayName", result.getDisplayName());
            redirectAttributes.addFlashAttribute("emailDelivered",
                    result.getDeliveryResult() != null && result.getDeliveryResult().isDelivered());
            redirectAttributes.addFlashAttribute("deliveryMessage",
                    result.getDeliveryResult() != null ? result.getDeliveryResult().getMessage() : null);

            return "redirect:/registration-success";

        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/registration-success")
    public String registrationSuccess(Model model) {
        return "auth/registration-success";
    }
}
