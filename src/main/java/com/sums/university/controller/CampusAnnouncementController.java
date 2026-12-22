package com.sums.university.controller;

import com.sums.university.security.CurrentUserService;
import com.sums.university.service.NotificationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CampusAnnouncementController {
    private final NotificationService notifications;
    private final CurrentUserService currentUser;

    public CampusAnnouncementController(NotificationService notifications, CurrentUserService currentUser) {
        this.notifications = notifications;
        this.currentUser = currentUser;
    }

    @GetMapping("/announcements")
    @PreAuthorize("hasAnyRole('ADMIN','LECTURER','STUDENT')")
    public String list(Model model) {
        model.addAttribute("announcements", notifications.getCampusAnnouncements(currentUser.getCurrentUserId()));
        return "notifications/announcements";
    }
}
