package com.sums.university.service;

import com.sums.university.dto.grades.BulkGradeEntryForm;
import com.sums.university.dto.grades.GradeEntryRowDTO;
import com.sums.university.dto.submissions.SubmissionGradeForm;
import com.sums.university.entity.*;
import com.sums.university.exception.SubmissionNotFoundException;
import com.sums.university.exception.SubmissionValidationException;
import com.sums.university.repository.AcademicAuditLogRepository;
import com.sums.university.repository.AssignmentSubmissionAttemptRepository;
import com.sums.university.repository.AssignmentSubmissionRepository;
import com.sums.university.repository.SubmissionFeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class SubmissionGradingService {

    private final AssignmentSubmissionRepository submissionRepository;
    private final AssignmentSubmissionAttemptRepository attemptRepository;
    private final SubmissionFeedbackRepository feedbackRepository;
    private final GradeService gradeService;
    private final SubmissionNotificationService notificationService;
    private final AcademicAuditLogRepository auditLogRepository;

    @Autowired
    public SubmissionGradingService(AssignmentSubmissionRepository submissionRepository,
                                   AssignmentSubmissionAttemptRepository attemptRepository,
                                   SubmissionFeedbackRepository feedbackRepository,
                                   @Autowired(required = false) GradeService gradeService,
                                   SubmissionNotificationService notificationService,
                                   AcademicAuditLogRepository auditLogRepository) {
        this.submissionRepository = submissionRepository;
        this.attemptRepository = attemptRepository;
        this.feedbackRepository = feedbackRepository;
        this.gradeService = gradeService;
        this.notificationService = notificationService;
        this.auditLogRepository = auditLogRepository;
    }

    public AssignmentSubmission gradeSubmission(SubmissionGradeForm form, Long lecturerId, String lecturerUsername) {
        AssignmentSubmission submission = submissionRepository.findByIdWithDetails(form.getSubmissionId())
                .orElseThrow(() -> new SubmissionNotFoundException("Submission not found with ID: " + form.getSubmissionId()));

        Assignment assignment = submission.getAssignment();
        BigDecimal maxScore = assignment != null && assignment.getMaxScore() != null ? assignment.getMaxScore() : BigDecimal.valueOf(100);

        BigDecimal score = form.getScore();
        if (score == null) {
            throw new SubmissionValidationException("Score is required.");
        }
        if (score.compareTo(BigDecimal.ZERO) < 0) {
            throw new SubmissionValidationException("Score cannot be negative.");
        }
        if (score.compareTo(maxScore) > 0) {
            throw new SubmissionValidationException("Score (" + score + ") cannot exceed maximum score (" + maxScore + ").");
        }

        LocalDateTime now = LocalDateTime.now();

        // 1. Update attempt
        AssignmentSubmissionAttempt attempt = null;
        if (form.getAttemptId() != null) {
            attempt = attemptRepository.findById(form.getAttemptId()).orElse(null);
        }
        if (attempt == null) {
            attempt = submission.getLatestAttempt();
        }

        if (attempt != null) {
            attempt.setScore(score);
            attempt.setAttemptStatus(SubmissionAttemptStatus.GRADED);
            attempt.setUpdatedAt(now);
            attemptRepository.save(attempt);

            // Optional general feedback
            if (form.getGeneralFeedback() != null && !form.getGeneralFeedback().isBlank()) {
                SubmissionFeedback feedback = new SubmissionFeedback(
                        attempt,
                        lecturerId,
                        lecturerUsername,
                        form.getGeneralFeedback(),
                        null,
                        null,
                        null,
                        "Graded by " + lecturerUsername,
                        true
                );
                feedbackRepository.save(feedback);
            }
        }

        // 2. Update logical submission
        submission.setGrade(score);
        submission.setStatus(SubmissionStatus.GRADED);
        submission.setGradedBy(lecturerUsername);
        submission.setGradedAt(now);
        if (form.getGeneralFeedback() != null && !form.getGeneralFeedback().isBlank()) {
            submission.setFeedback(form.getGeneralFeedback());
        }
        AssignmentSubmission saved = submissionRepository.save(submission);

        // 3. Synchronize with GradeService if assignment is linked to an Assessment
        if (form.isSyncWithAssessment() && assignment != null && assignment.getAssessment() != null && gradeService != null) {
            try {
                Assessment assessment = assignment.getAssessment();
                java.util.Map<Long, BigDecimal> scoresMap = java.util.Map.of(submission.getStudent().getId(), score);
                java.util.Map<Long, String> feedbackMap = (form.getGeneralFeedback() != null && !form.getGeneralFeedback().isBlank())
                        ? java.util.Map.of(submission.getStudent().getId(), form.getGeneralFeedback())
                        : java.util.Collections.emptyMap();

                gradeService.saveAssessmentScores(assessment.getId(), scoresMap, feedbackMap, lecturerUsername);
            } catch (Exception ex) {
                // Log and allow submission grading to succeed
                System.err.println("Notice: Could not auto-sync submission grade with GradeService: " + ex.getMessage());
            }
        }

        // 4. Audit Log
        auditLogRepository.save(new AcademicAuditLog(
                lecturerUsername != null ? lecturerUsername : "SYSTEM",
                "SUBMISSION_GRADED",
                "AssignmentSubmission",
                saved.getId(),
                "Graded submission ID " + saved.getId() + " with score: " + score + " / " + maxScore,
                "127.0.0.1"
        ));

        // 5. Notification
        notificationService.notifyGradeAvailable(saved);

        return saved;
    }
}
