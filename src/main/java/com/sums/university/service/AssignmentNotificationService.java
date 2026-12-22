package com.sums.university.service;

import com.sums.university.entity.Assignment;
import com.sums.university.entity.Enrollment;
import com.sums.university.entity.EnrollmentStatus;
import com.sums.university.entity.User;
import com.sums.university.repository.EnrollmentRepository;
import com.sums.university.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class AssignmentNotificationService {

    private static final Logger log = LoggerFactory.getLogger(AssignmentNotificationService.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public AssignmentNotificationService(EnrollmentRepository enrollmentRepository,
                                         UserRepository userRepository,
                                         NotificationService notificationService) {
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public void notifyAssignmentPublished(Assignment assignment) {
        if (assignment == null || assignment.getClassSection() == null) {
            return;
        }

        Long sectionId = assignment.getClassSection().getId();
        List<Enrollment> enrollments = enrollmentRepository.findByClassSectionIdAndStatus(sectionId, EnrollmentStatus.ENROLLED);

        String courseCode = assignment.getClassSection().getCourse() != null
                ? assignment.getClassSection().getCourse().getCourseCode()
                : "Course";
        String formattedDue = assignment.getDueAt() != null ? assignment.getDueAt().format(TIME_FORMATTER) : "TBD";
        String title = "New Assignment: " + assignment.getTitle();
        String message = String.format("A new %s has been published for %s (%s). Due date: %s.",
                assignment.getAssignmentType().getDisplayName(),
                courseCode,
                assignment.getClassSection().getSectionCode(),
                formattedDue);
        String url = "/student/assignments/" + assignment.getId();

        Set<Long> notifiedUserIds = new HashSet<>();
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getStudent() != null) {
                userRepository.findByStudentId(enrollment.getStudent().getId()).ifPresent(user -> {
                    if (notifiedUserIds.add(user.getId())) {
                        try {
                            notificationService.createNotification(user.getId(), title, message, "ASSIGNMENT", url);
                        } catch (Exception e) {
                            log.warn("Failed to notify user {}: {}", user.getUsername(), e.getMessage());
                        }
                    }
                });
            }
        }
        log.info("Notified {} enrolled students for published assignment ID: {}", notifiedUserIds.size(), assignment.getId());
    }

    public void notifyAssignmentCancelled(Assignment assignment) {
        if (assignment == null || assignment.getClassSection() == null) {
            return;
        }

        Long sectionId = assignment.getClassSection().getId();
        List<Enrollment> enrollments = enrollmentRepository.findByClassSectionIdAndStatus(sectionId, EnrollmentStatus.ENROLLED);

        String courseCode = assignment.getClassSection().getCourse() != null
                ? assignment.getClassSection().getCourse().getCourseCode()
                : "Course";
        String title = "Assignment Cancelled: " + assignment.getTitle();
        String message = String.format("The assignment '%s' for %s (%s) has been cancelled by the instructor.",
                assignment.getTitle(),
                courseCode,
                assignment.getClassSection().getSectionCode());
        String url = "/student/assignments";

        Set<Long> notifiedUserIds = new HashSet<>();
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getStudent() != null) {
                userRepository.findByStudentId(enrollment.getStudent().getId()).ifPresent(user -> {
                    if (notifiedUserIds.add(user.getId())) {
                        try {
                            notificationService.createNotification(user.getId(), title, message, "ASSIGNMENT", url);
                        } catch (Exception e) {
                            log.warn("Failed to notify user {}: {}", user.getUsername(), e.getMessage());
                        }
                    }
                });
            }
        }
    }

    public void notifyDeadlineApproaching(Assignment assignment) {
        if (assignment == null || assignment.getClassSection() == null) {
            return;
        }

        Long sectionId = assignment.getClassSection().getId();
        List<Enrollment> enrollments = enrollmentRepository.findByClassSectionIdAndStatus(sectionId, EnrollmentStatus.ENROLLED);

        String courseCode = assignment.getClassSection().getCourse() != null
                ? assignment.getClassSection().getCourse().getCourseCode()
                : "Course";
        String formattedDue = assignment.getDueAt() != null ? assignment.getDueAt().format(TIME_FORMATTER) : "Soon";
        String title = "Deadline Approaching: " + assignment.getTitle();
        String message = String.format("Reminder: Assignment '%s' for %s is due soon on %s. Please review your submission.",
                assignment.getTitle(),
                courseCode,
                formattedDue);
        String url = "/student/assignments/" + assignment.getId();

        Set<Long> notifiedUserIds = new HashSet<>();
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getStudent() != null) {
                userRepository.findByStudentId(enrollment.getStudent().getId()).ifPresent(user -> {
                    if (notifiedUserIds.add(user.getId())) {
                        try {
                            notificationService.createNotification(user.getId(), title, message, "DEADLINE", url);
                        } catch (Exception e) {
                            log.warn("Failed to notify user {}: {}", user.getUsername(), e.getMessage());
                        }
                    }
                });
            }
        }
    }
}

