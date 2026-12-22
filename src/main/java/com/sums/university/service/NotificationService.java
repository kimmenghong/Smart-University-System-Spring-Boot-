package com.sums.university.service;

import com.sums.university.dto.notification.NotificationDTO;
import com.sums.university.entity.Notification;
import com.sums.university.entity.User;
import com.sums.university.repository.NotificationRepository;
import com.sums.university.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class NotificationService {

    public static final String STUDY_MATERIAL_CATEGORY = "STUDY_MATERIAL";

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository, UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Page<NotificationDTO> getUserNotifications(Long userId, Pageable pageable) {
        if (userId == null) {
            return Page.empty(pageable);
        }
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(NotificationDTO::new);
    }

    @Transactional(readOnly = true)
    public List<NotificationDTO> getRecentUserNotifications(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return notificationRepository.findTop10ByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(NotificationDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<NotificationDTO> getCampusAnnouncements(Long userId) {
        if (userId == null) return List.of();
        return notificationRepository.findTop30ByUserIdAndCategoryOrderByCreatedAtDesc(userId, "CAMPUS_ANNOUNCEMENT")
                .stream().map(NotificationDTO::new).toList();
    }

    /** Returns the latest study notes delivered to this account, without changing read state. */
    @Transactional(readOnly = true)
    public List<NotificationDTO> getStudyMaterials(Long userId) {
        if (userId == null) return List.of();
        return notificationRepository.findTop30ByUserIdAndCategoryOrderByCreatedAtDesc(userId, STUDY_MATERIAL_CATEGORY)
                .stream().map(NotificationDTO::new).toList();
    }

    @Transactional(readOnly = true)
    public long getUnreadNotificationCount(Long userId) {
        if (userId == null) {
            return 0;
        }
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    public NotificationDTO createNotification(Long userId, String title, String message, String category, String targetUrl) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        Notification notification = new Notification(user, title, message, category, targetUrl);
        Notification saved = notificationRepository.save(notification);
        return new NotificationDTO(saved);
    }

    public boolean markAsRead(Long notificationId, Long authenticatedUserId) {
        if (notificationId == null || authenticatedUserId == null) {
            return false;
        }

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found with ID: " + notificationId));

        // Strict ownership check: Anti-IDOR enforcement
        if (notification.getUser() == null || !authenticatedUserId.equals(notification.getUser().getId())) {
            throw new AccessDeniedException("Access Denied: You do not own this notification.");
        }

        if (!notification.isRead()) {
            notification.markAsRead();
            notificationRepository.save(notification);
        }
        return true;
    }

    /**
     * Marks only this user's unread notifications; earlier read timestamps remain unchanged.
     * The bulk repository operation flushes pending changes and clears managed entities so
     * subsequent reads do not return stale notification states in the same transaction.
     */
    public void markAllAsRead(Long authenticatedUserId) {
        if (authenticatedUserId == null) {
            return;
        }
        notificationRepository.markUnreadAsRead(authenticatedUserId, java.time.LocalDateTime.now());
    }
}
