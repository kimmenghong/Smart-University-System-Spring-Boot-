package com.sums.university.controller;

import com.sums.university.security.CurrentUserService;
import com.sums.university.service.NotificationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StudyMaterialController {
    private final NotificationService notifications;
    private final CurrentUserService currentUser;

    public StudyMaterialController(NotificationService notifications, CurrentUserService currentUser) {
        this.notifications = notifications;
        this.currentUser = currentUser;
    }

    @GetMapping("/study-materials")
    @PreAuthorize("hasAnyRole('LECTURER', 'STUDENT')")
    public String list(Model model) {
        model.addAttribute("studyMaterials", notifications.getStudyMaterials(currentUser.getCurrentUserId()));
        model.addAttribute("currentUser", currentUser.getCurrentUserDetails());
        model.addAttribute("activeNav", "study-materials");
        return "study-materials/index";
    }
}
