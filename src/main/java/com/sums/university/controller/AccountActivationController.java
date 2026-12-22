package com.sums.university.controller;

import com.sums.university.dto.auth.AccountActivationResultDTO;
import com.sums.university.dto.auth.ResendVerificationForm;
import com.sums.university.service.AccountActivationService;
import com.sums.university.service.VerificationEmailService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AccountActivationController {

    private final AccountActivationService activationService;

    public AccountActivationController(AccountActivationService activationService) {
        this.activationService = activationService;
    }

    @GetMapping({"/activate", "/activation"})
    public String activateGet(@RequestParam(value = "token", required = false) String token,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (token != null && !token.isBlank()) {
            AccountActivationResultDTO result = activationService.activateAccount(token.trim());
            if (result.isSuccessful()) {
                redirectAttributes.addFlashAttribute("successMessage", result.getMessage());
                redirectAttributes.addFlashAttribute("username", result.getUsername());
                return "redirect:/activation-success";
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", result.getMessage());
                redirectAttributes.addFlashAttribute("status", result.getStatus().name());
                return "redirect:/activation-error?reason=" + result.getStatus().name().toLowerCase();
            }
        }
        return "auth/activation";
    }

    @PostMapping({"/activate", "/activation"})
    public String activatePost(@RequestParam("token") String token,
                               RedirectAttributes redirectAttributes) {
        AccountActivationResultDTO result = activationService.activateAccount(token != null ? token.trim() : null);
        if (result.isSuccessful()) {
            redirectAttributes.addFlashAttribute("successMessage", result.getMessage());
            redirectAttributes.addFlashAttribute("username", result.getUsername());
            return "redirect:/activation-success";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", result.getMessage());
            redirectAttributes.addFlashAttribute("status", result.getStatus().name());
            return "redirect:/activation-error?reason=" + result.getStatus().name().toLowerCase();
        }
    }

    @GetMapping("/activation-success")
    public String activationSuccess(Model model) {
        return "auth/activation-success";
    }

    @GetMapping("/activation-error")
    public String activationError(@RequestParam(value = "reason", required = false) String reason,
                                  Model model) {
        model.addAttribute("reason", reason);
        return "auth/activation-error";
    }

    @GetMapping("/resend-verification")
    public String resendVerificationPage(@RequestParam(value = "sent", required = false) String sent,
                                         Model model) {
        if (!model.containsAttribute("resendForm")) {
            model.addAttribute("resendForm", new ResendVerificationForm());
        }
        if (sent != null) {
            model.addAttribute("infoMessage",
                    "If an unverified account is registered with this email, a fresh activation link has been dispatched.");
        }
        return "auth/resend-verification";
    }

    @PostMapping("/resend-verification")
    public String processResendVerification(@Valid @ModelAttribute("resendForm") ResendVerificationForm form,
                                            BindingResult bindingResult,
                                            Model model,
                                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "auth/resend-verification";
        }

        try {
            VerificationEmailService.DeliveryResult deliveryResult =
                    activationService.resendVerificationEmail(form.getEmail());

            redirectAttributes.addFlashAttribute("infoMessage", deliveryResult.getMessage());
            redirectAttributes.addFlashAttribute("emailDelivered", deliveryResult.isDelivered());

            return "redirect:/resend-verification?sent=true";

        } catch (IllegalStateException ex) {
            model.addAttribute("warningMessage", ex.getMessage());
            return "auth/resend-verification";
        }
    }
}
