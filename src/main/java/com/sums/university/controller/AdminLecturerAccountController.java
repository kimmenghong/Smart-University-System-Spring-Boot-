package com.sums.university.controller;

import com.sums.university.dto.auth.LecturerAccountForm;
import com.sums.university.service.LecturerAccountService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/lecturers")
@PreAuthorize("hasRole('ADMIN')")
public class AdminLecturerAccountController {

    private final LecturerAccountService lecturerAccountService;

    public AdminLecturerAccountController(LecturerAccountService lecturerAccountService) {
        this.lecturerAccountService = lecturerAccountService;
    }

    @GetMapping("/new")
    public String newLecturerAccountPage(@RequestParam(value = "created", required = false) String created,
                                         Model model) {
        if (!model.containsAttribute("lecturerAccountForm")) {
            model.addAttribute("lecturerAccountForm", new LecturerAccountForm());
        }
        model.addAttribute("activeNav", "accounts");
        return "admin/lecturer-account-form";
    }

    @PostMapping("/new")
    public String processCreateLecturer(@Valid @ModelAttribute("lecturerAccountForm") LecturerAccountForm form,
                                        BindingResult bindingResult,
                                        Authentication authentication,
                                        Model model,
                                        RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("activeNav", "accounts");
            return "admin/lecturer-account-form";
        }

        try {
            String adminUsername = authentication != null ? authentication.getName() : "ADMIN";
            LecturerAccountService.LecturerCreationResult result =
                    lecturerAccountService.createLecturerAccount(form, adminUsername);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Faculty account created successfully for " + result.getUser().getDisplayName() + "!");
            redirectAttributes.addFlashAttribute("createdUsername", result.getUser().getUsername());
            redirectAttributes.addFlashAttribute("createdEmail", result.getUser().getEmail());
            redirectAttributes.addFlashAttribute("activationUrl", result.getActivationUrl());
            redirectAttributes.addFlashAttribute("rawToken", result.getRawToken());
            redirectAttributes.addFlashAttribute("emailDispatched", result.isEmailDispatched());
            redirectAttributes.addFlashAttribute("deliveryMessage", result.getMessage());

            return "redirect:/admin/lecturers/new?created=true";

        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("activeNav", "accounts");
            return "admin/lecturer-account-form";
        }
    }
}
