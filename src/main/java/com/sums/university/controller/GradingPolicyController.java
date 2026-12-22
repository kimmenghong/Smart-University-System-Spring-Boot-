package com.sums.university.controller;

import com.sums.university.dto.gpa.GradingPolicyForm;
import com.sums.university.dto.gpa.GradingScaleEntryForm;
import com.sums.university.entity.GradingPolicy;
import com.sums.university.entity.RepeatCoursePolicy;
import com.sums.university.repository.GradingPolicyRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.GradingPolicyService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/grading-policies")
@PreAuthorize("hasRole('ROLE_ADMIN')")
public class GradingPolicyController {

    private final GradingPolicyService policyService;
    private final GradingPolicyRepository policyRepository;
    private final CurrentUserService currentUserService;

    public GradingPolicyController(GradingPolicyService policyService,
                                   GradingPolicyRepository policyRepository,
                                   CurrentUserService currentUserService) {
        this.policyService = policyService;
        this.policyRepository = policyRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String listPolicies(Model model) {
        List<GradingPolicy> policies = policyRepository.findAllByOrderByCreatedAtDesc();
        model.addAttribute("policies", policies);
        model.addAttribute("pageTitle", "Academic Grading Policies · AGU");
        model.addAttribute("activeNav", "grading-policies");
        return "academic/grading-policies";
    }

    @GetMapping("/new")
    public String newPolicyForm(Model model) {
        GradingPolicyForm form = new GradingPolicyForm();
        form.setPolicyCode("AGU-POL-2027");
        form.setPolicyName("AGU Undergraduate Standard Grading Policy");
        form.setRepeatPolicy(RepeatCoursePolicy.LATEST_ATTEMPT_COUNTS);

        // Pre-fill standard entries
        List<GradingScaleEntryForm> entries = new ArrayList<>();
        entries.add(new GradingScaleEntryForm("A", new BigDecimal("85.00"), new BigDecimal("100.00"), new BigDecimal("4.00"), true, "Excellent"));
        entries.add(new GradingScaleEntryForm("B+", new BigDecimal("75.00"), new BigDecimal("84.99"), new BigDecimal("3.50"), true, "Very Good"));
        entries.add(new GradingScaleEntryForm("B", new BigDecimal("70.00"), new BigDecimal("74.99"), new BigDecimal("3.00"), true, "Good"));
        entries.add(new GradingScaleEntryForm("C+", new BigDecimal("65.00"), new BigDecimal("69.99"), new BigDecimal("2.50"), true, "Above Average"));
        entries.add(new GradingScaleEntryForm("C", new BigDecimal("60.00"), new BigDecimal("64.99"), new BigDecimal("2.00"), true, "Average"));
        entries.add(new GradingScaleEntryForm("D", new BigDecimal("50.00"), new BigDecimal("59.99"), new BigDecimal("1.00"), true, "Pass"));
        entries.add(new GradingScaleEntryForm("F", new BigDecimal("0.00"), new BigDecimal("49.99"), BigDecimal.ZERO, false, "Fail"));
        form.setEntries(entries);

        model.addAttribute("form", form);
        model.addAttribute("repeatPolicies", RepeatCoursePolicy.values());
        model.addAttribute("pageTitle", "Configure Academic Grading Policy · AGU");
        model.addAttribute("activeNav", "grading-policies");
        return "academic/grading-policy-form";
    }

    @PostMapping
    public String savePolicy(@Valid @ModelAttribute("form") GradingPolicyForm form,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("repeatPolicies", RepeatCoursePolicy.values());
            model.addAttribute("pageTitle", "Configure Academic Grading Policy · AGU");
            model.addAttribute("activeNav", "grading-policies");
            return "academic/grading-policy-form";
        }

        try {
            policyService.savePolicy(form, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Academic grading policy saved and validated successfully.");
        } catch (Exception e) {
            model.addAttribute("errorMessage", "The grading policy could not be saved. Check the policy code and grade ranges, then try again.");
            model.addAttribute("repeatPolicies", RepeatCoursePolicy.values());
            model.addAttribute("pageTitle", "Configure Academic Grading Policy · AGU");
            model.addAttribute("activeNav", "grading-policies");
            return "academic/grading-policy-form";
        }

        return "redirect:/admin/grading-policies";
    }
}

