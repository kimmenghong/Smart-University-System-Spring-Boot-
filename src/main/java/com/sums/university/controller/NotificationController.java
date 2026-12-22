package com.sums.university.controller;

import com.sums.university.dto.notification.NotificationDTO;
import com.sums.university.security.CurrentUserService;
import com.sums.university.security.CustomUserDetails;
import com.sums.university.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/notifications")
@PreAuthorize("isAuthenticated()")
public class NotificationController {

    private final NotificationService notificationService;
    private final CurrentUserService currentUserService;

    public NotificationController(NotificationService notificationService, CurrentUserService currentUserService) {
        this.notificationService = notificationService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String viewNotifications(@RequestParam(value = "page", defaultValue = "0") int page,
                                    @RequestParam(value = "size", defaultValue = "10") int size,
                                    Model model) {
        Long currentUserId = currentUserService.getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size);
        Page<NotificationDTO> notificationPage = notificationService.getUserNotifications(currentUserId, pageable);
        long unreadCount = notificationService.getUnreadNotificationCount(currentUserId);

        model.addAttribute("notificationPage", notificationPage);
        model.addAttribute("notifications", notificationPage.getContent());
        model.addAttribute("unreadCount", unreadCount);
        model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
        model.addAttribute("activeNav", "notifications");

        return "notifications/list";
    }

    @PostMapping("/{id}/read")
    public String markNotificationRead(@PathVariable("id") Long id,
                                       @RequestParam(value = "redirect", required = false) String redirectUrl,
                                       RedirectAttributes redirectAttributes) {
        Long currentUserId = currentUserService.getCurrentUserId();
        try {
            notificationService.markAsRead(id, currentUserId);
            redirectAttributes.addFlashAttribute("successMessage", "Notification marked as read.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        if (redirectUrl != null && !redirectUrl.isBlank() && redirectUrl.startsWith("/")) {
            return "redirect:" + redirectUrl;
        }
        return "redirect:/notifications";
    }

    @PostMapping("/read-all")
    public String markAllNotificationsRead(RedirectAttributes redirectAttributes) {
        Long currentUserId = currentUserService.getCurrentUserId();
        notificationService.markAllAsRead(currentUserId);
        redirectAttributes.addFlashAttribute("successMessage", "All notifications marked as read.");
        return "redirect:/notifications";
    }

    @GetMapping("/unread-count")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getUnreadCount() {
        Long currentUserId = currentUserService.getCurrentUserId();
        long count = notificationService.getUnreadNotificationCount(currentUserId);
        return ResponseEntity.ok(Map.of("unreadCount", count));
    }

    @GetMapping("/api/recent")
    @ResponseBody
    public ResponseEntity<List<NotificationDTO>> getRecentNotifications() {
        Long currentUserId = currentUserService.getCurrentUserId();
        if (currentUserId == null) {
            return ResponseEntity.ok(Collections.emptyList());
        }
        List<NotificationDTO> list = notificationService.getRecentUserNotifications(currentUserId);
        return ResponseEntity.ok(list);
    }
}
