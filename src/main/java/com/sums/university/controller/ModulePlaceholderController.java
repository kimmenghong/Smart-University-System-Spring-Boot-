package com.sums.university.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ModulePlaceholderController {








    @GetMapping("/fees")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public String fees(Model model) {
        return placeholder(model, "Tuition & Fees", "Semester Invoices, Receipts & Payment History", "fees", "credit-card");
    }

    @GetMapping("/library")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER', 'STUDENT')")
    public String library(Model model) {
        return placeholder(model, "University Digital Library", "Catalog Search, eBooks & Loan Records", "library", "book");
    }

    @GetMapping("/messages")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER', 'STUDENT')")
    public String messages(Model model) {
        return placeholder(model, "Academic Messaging", "Direct Messages with Lecturers and Advisors", "messages", "chat-dots");
    }

    private String placeholder(Model model, String title, String description, String activeNav, String icon) {
        model.addAttribute("pageTitle", title);
        model.addAttribute("pageDescription", description);
        model.addAttribute("activeNav", activeNav);
        model.addAttribute("iconName", icon);
        return "common/placeholder";
    }
}
