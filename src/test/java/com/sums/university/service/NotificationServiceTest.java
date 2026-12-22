package com.sums.university.service;

import com.sums.university.dto.notification.NotificationDTO;
import com.sums.university.entity.Notification;
import com.sums.university.entity.Role;
import com.sums.university.entity.User;
import com.sums.university.repository.NotificationRepository;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.support.SecurityTestFixtures;
import com.sums.university.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class NotificationServiceTest {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired private jakarta.persistence.EntityManagerFactory entityManagerFactory;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User user1;
    private User user2;

    @BeforeEach
    void setup() {
        Role studentRole = roleRepository.findByName(SecurityTestFixtures.ROLE_STUDENT).orElseGet(() -> {
            Role r = new Role();
            r.setName(SecurityTestFixtures.ROLE_STUDENT);
            return roleRepository.save(r);
        });

        user1 = userRepository.save(TestDataFactory.createActiveUser(
                "notif_user1", "notif1@agu.edu.kh", "pass123", studentRole, passwordEncoder
        ));

        user2 = userRepository.save(TestDataFactory.createActiveUser(
                "notif_user2", "notif2@agu.edu.kh", "pass123", studentRole, passwordEncoder
        ));
    }

    @Test
    @DisplayName("1. Create and retrieve notifications for a user")
    void testCreateAndRetrieveNotifications() {
        NotificationDTO notif = notificationService.createNotification(
                user1.getId(), "Welcome to AGU", "Your account has been activated.", "SYSTEM", "/dashboard"
        );

        assertThat(notif.getId()).isNotNull();
        assertEquals("Welcome to AGU", notif.getTitle());
        assertFalse(notif.isRead());

        List<NotificationDTO> recent = notificationService.getRecentUserNotifications(user1.getId());
        assertThat(recent).hasSize(1);
        assertEquals("Welcome to AGU", recent.get(0).getTitle());

        long unreadCount = notificationService.getUnreadNotificationCount(user1.getId());
        assertEquals(1, unreadCount);
    }

    @Test
    @DisplayName("2. User marks own notification as read successfully")
    void testMarkAsReadOwnNotification() {
        NotificationDTO notif = notificationService.createNotification(
                user1.getId(), "Exam Schedule", "Final exam schedule is posted.", "ACADEMIC", "/exams"
        );

        boolean marked = notificationService.markAsRead(notif.getId(), user1.getId());
        assertTrue(marked);

        long unreadCount = notificationService.getUnreadNotificationCount(user1.getId());
        assertEquals(0, unreadCount);
    }

    @Test
    @DisplayName("3. Anti-IDOR: User cannot mark another user's notification as read")
    void testAntiIdorNotificationAccessDenied() {
        NotificationDTO notifUser1 = notificationService.createNotification(
                user1.getId(), "Personal Alert", "Confidential grade notification.", "GRADES", "/grades"
        );

        // User2 attempts to mark User1's notification as read
        assertThrows(AccessDeniedException.class, () -> {
            notificationService.markAsRead(notifUser1.getId(), user2.getId());
        });
    }

    @Test
    @DisplayName("4. Mark all notifications as read for user")
    void testMarkAllAsRead() {
        notificationService.createNotification(user1.getId(), "Alert 1", "Msg 1", "SYSTEM", "/");
        notificationService.createNotification(user1.getId(), "Alert 2", "Msg 2", "SYSTEM", "/");

        assertEquals(2, notificationService.getUnreadNotificationCount(user1.getId()));

        notificationRepository.flush();
        var statistics = entityManagerFactory.unwrap(org.hibernate.SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();
        try {
            notificationService.markAllAsRead(user1.getId());
            assertEquals(1, statistics.getPrepareStatementCount(), "Bulk marking must issue one database statement");
        } finally {
            statistics.setStatisticsEnabled(false);
        }
        assertEquals(0, notificationService.getUnreadNotificationCount(user1.getId()));
    }
    @Test
    void bulkReadPreservesOtherUsersAndExistingReadTimestamps() {
        var old = notificationService.createNotification(user1.getId(), "Old", "Message", "SYSTEM", "/");
        notificationService.markAsRead(old.getId(), user1.getId());
        var existing = notificationRepository.findById(old.getId()).orElseThrow();
        existing.setReadAt(java.time.LocalDateTime.of(2020, 1, 1, 12, 0));
        notificationRepository.saveAndFlush(existing);
        var timestamp = existing.getReadAt();
        notificationService.createNotification(user1.getId(), "New", "Message", "SYSTEM", "/");
        notificationService.createNotification(user2.getId(), "Private", "Message", "SYSTEM", "/");
        notificationRepository.flush();
        var statistics = entityManagerFactory.unwrap(org.hibernate.SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();
        try {
            notificationService.markAllAsRead(user1.getId());
            assertEquals(1, statistics.getPrepareStatementCount(), "Bulk marking must issue one database statement");
        } finally {
            statistics.setStatisticsEnabled(false);
        }
        assertEquals(0, notificationService.getUnreadNotificationCount(user1.getId()));
        assertEquals(1, notificationService.getUnreadNotificationCount(user2.getId()));
        assertEquals(timestamp, notificationRepository.findById(old.getId()).orElseThrow().getReadAt());
    }
}
