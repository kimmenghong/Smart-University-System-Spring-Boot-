package com.sums.university.controller;

import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.service.StudentAccountLinkingService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/student-linking")
@PreAuthorize("hasRole('ADMIN')")
public class AdminStudentLinkingController {

    private final StudentAccountLinkingService linkingService;

    public AdminStudentLinkingController(StudentAccountLinkingService linkingService) {
        this.linkingService = linkingService;
    }

    @GetMapping
    public String studentLinkingPage(Model model) {
        List<User> unlinkedUsers = linkingService.getUnlinkedStudentUsers();
        List<Student> students = linkingService.getAllAcademicStudents();

        model.addAttribute("unlinkedUsers", unlinkedUsers);
        model.addAttribute("students", students);
        model.addAttribute("activeNav", "accounts");
        return "admin/student-linking";
    }

    @PostMapping("/link")
    public String processLink(@RequestParam("userId") Long userId,
                              @RequestParam("studentId") Long studentId,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            String adminUsername = authentication != null ? authentication.getName() : "ADMIN";
            linkingService.linkAccountToStudent(userId, studentId, adminUsername);
            redirectAttributes.addFlashAttribute("successMessage",
                    "User account ID #" + userId + " successfully linked to Academic Student ID #" + studentId + "!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/student-linking";
    }

    @PostMapping("/unlink")
    public String processUnlink(@RequestParam("userId") Long userId,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        try {
            String adminUsername = authentication != null ? authentication.getName() : "ADMIN";
            boolean unlinked = linkingService.unlinkAccount(userId, adminUsername);
            if (unlinked) {
                redirectAttributes.addFlashAttribute("successMessage", "Account successfully unlinked from student record.");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "No linked student record found for this user.");
            }
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/student-linking";
    }
}
