package com.sums.university.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller for Aurelia Global University (AGU) public landing page
 * and public university information sections.
 */
@Controller
public class HomeController {

    /**
     * Serves the public AGU Welcome Page at GET /.
     * Includes authentication context so logged-in users see direct dashboard navigation.
     */
    @GetMapping("/")
    public String home(Model model) {
        populateAuthContext(model);
        model.addAttribute("activePage", "home");
        return "public/home";
    }

    @GetMapping("/about")
    public String about(Model model) {
        populateAuthContext(model);
        model.addAttribute("activePage", "about");
        return "public/home";
    }

    @GetMapping("/programs")
    public String programs(Model model) {
        populateAuthContext(model);
        model.addAttribute("activePage", "programs");
        return "public/home";
    }

    @GetMapping("/admissions")
    public String admissions(Model model) {
        populateAuthContext(model);
        model.addAttribute("activePage", "admissions");
        return "public/home";
    }

    @GetMapping("/campus-life")
    public String campusLife(Model model) {
        populateAuthContext(model);
        model.addAttribute("activePage", "campus-life");
        return "public/home";
    }

    @GetMapping("/contact")
    public String contact(Model model) {
        populateAuthContext(model);
        model.addAttribute("activePage", "contact");
        return "public/home";
    }

    /**
     * Advising and Appointments information page (labeled Coming Soon).
     */
    @GetMapping("/appointments")
    public String appointments(Model model) {
        populateAuthContext(model);
        model.addAttribute("activePage", "appointments");
        return "public/appointments";
    }

    private void populateAuthContext(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAuthenticated = auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);

        model.addAttribute("isAuthenticated", isAuthenticated);

        if (isAuthenticated) {
            model.addAttribute("username", auth.getName());

            boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
            boolean isLecturer = auth.getAuthorities().stream().anyMatch(a -> "ROLE_LECTURER".equals(a.getAuthority()));
            boolean isStudent = auth.getAuthorities().stream().anyMatch(a -> "ROLE_STUDENT".equals(a.getAuthority()));

            String dashboardUrl = "/dashboard";
            String dashboardLabel = "Student Portal";
            if (isAdmin) {
                dashboardUrl = "/admin/dashboard";
                dashboardLabel = "Admin Dashboard";
            } else if (isLecturer) {
                dashboardUrl = "/lecturer/dashboard";
                dashboardLabel = "Lecturer Portal";
            }

            model.addAttribute("dashboardUrl", dashboardUrl);
            model.addAttribute("dashboardLabel", dashboardLabel);
            model.addAttribute("isAdmin", isAdmin);
            model.addAttribute("isLecturer", isLecturer);
            model.addAttribute("isStudent", isStudent);
        } else {
            model.addAttribute("dashboardUrl", "/login");
            model.addAttribute("dashboardLabel", "Student Login");
        }
    }
}
