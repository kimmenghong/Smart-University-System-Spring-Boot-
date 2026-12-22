package com.sums.university.service;

import com.sums.university.entity.AssignmentSubmission;
import com.sums.university.entity.SubmissionFeedback;
import com.sums.university.entity.User;
import com.sums.university.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SubmissionNotificationService {

    private static final Logger log = LoggerFactory.getLogger(SubmissionNotificationService.class);
    private static final String NOTIFICATION_CATEGORY = "ACADEMIC";

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public SubmissionNotificationService(NotificationService notificationService, UserRepository userRepository) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    public void notifySubmissionReceived(AssignmentSubmission submission) {
        if (submission == null || submission.getAssignment() == null || submission.getAssignment().getClassSection() == null) {
            return;
        }

        User lecturer = submission.getAssignment().getClassSection().getLecturer();
        if (lecturer == null) return;

        String studentName = submission.getStudent() != null ? submission.getStudent().getDisplayName() : "Student";
        String assignmentTitle = submission.getAssignment().getTitle();
        String title = "New Submission: " + assignmentTitle;
        String message = String.format("%s submitted work for '%s' (Attempt #%d).",
                studentName, assignmentTitle, submission.getCurrentAttemptNumber());
        String link = "/lecturer/submissions/" + submission.getId();

        try {
            notificationService.createNotification(lecturer.getId(), title, message, NOTIFICATION_CATEGORY, link);
        } catch (Exception e) {
            log.warn("Failed to notify lecturer {}: {}", lecturer.getUsername(), e.getMessage());
        }
    }

    public void notifyFeedbackAdded(AssignmentSubmission submission, SubmissionFeedback feedback) {
        if (submission == null || submission.getStudent() == null || !feedback.isStudentVisible()) {
            return;
        }

        userRepository.findByStudentId(submission.getStudent().getId()).ifPresent(user -> {
            String assignmentTitle = submission.getAssignment() != null ? submission.getAssignment().getTitle() : "Assignment";
            String title = "Feedback Received: " + assignmentTitle;
            String message = String.format("Instructor feedback is now available for your submission on '%s'.", assignmentTitle);
            String link = "/student/submissions/" + submission.getId();
            try {
                notificationService.createNotification(user.getId(), title, message, NOTIFICATION_CATEGORY, link);
            } catch (Exception e) {
                log.warn("Failed to notify student {}: {}", user.getUsername(), e.getMessage());
            }
        });
    }

    public void notifyReturnedForRevision(AssignmentSubmission submission, String instructions) {
        if (submission == null || submission.getStudent() == null) {
            return;
        }

        userRepository.findByStudentId(submission.getStudent().getId()).ifPresent(user -> {
            String assignmentTitle = submission.getAssignment() != null ? submission.getAssignment().getTitle() : "Assignment";
            String title = "Revision Requested: " + assignmentTitle;
            String message = String.format("Your submission for '%s' was returned for revision. Please review feedback and submit an updated version.", assignmentTitle);
            String link = "/student/assignments/" + (submission.getAssignment() != null ? submission.getAssignment().getId() : "") + "/submit";
            try {
                notificationService.createNotification(user.getId(), title, message, NOTIFICATION_CATEGORY, link);
            } catch (Exception e) {
                log.warn("Failed to notify student {}: {}", user.getUsername(), e.getMessage());
            }
        });
    }

    public void notifyGradeAvailable(AssignmentSubmission submission) {
        if (submission == null || submission.getStudent() == null) {
            return;
        }

        userRepository.findByStudentId(submission.getStudent().getId()).ifPresent(user -> {
            String assignmentTitle = submission.getAssignment() != null ? submission.getAssignment().getTitle() : "Assignment";
            String title = "Grade Published: " + assignmentTitle;
            String message = String.format("Your official grade for '%s' is now available.", assignmentTitle);
            String link = "/student/submissions/" + submission.getId();
            try {
                notificationService.createNotification(user.getId(), title, message, NOTIFICATION_CATEGORY, link);
            } catch (Exception e) {
                log.warn("Failed to notify student {}: {}", user.getUsername(), e.getMessage());
            }
        });
    }
}
