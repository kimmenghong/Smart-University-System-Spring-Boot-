package com.sums.university.service;

import com.sums.university.dto.submissions.*;
import com.sums.university.entity.*;
import com.sums.university.exception.SubmissionNotFoundException;
import com.sums.university.exception.SubmissionValidationException;
import com.sums.university.repository.AssignmentSubmissionAttemptRepository;
import com.sums.university.repository.AssignmentSubmissionRepository;
import com.sums.university.repository.GradePublicationRepository;
import com.sums.university.repository.SubmissionFeedbackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SubmissionReviewService {

    private final AssignmentSubmissionRepository submissionRepository;
    private final AssignmentSubmissionAttemptRepository attemptRepository;
    private final SubmissionFeedbackRepository feedbackRepository;
    private final GradePublicationRepository publicationRepository;
    private final SubmissionNotificationService notificationService;

    public SubmissionReviewService(AssignmentSubmissionRepository submissionRepository,
                                  AssignmentSubmissionAttemptRepository attemptRepository,
                                  SubmissionFeedbackRepository feedbackRepository,
                                  GradePublicationRepository publicationRepository,
                                  SubmissionNotificationService notificationService) {
        this.submissionRepository = submissionRepository;
        this.attemptRepository = attemptRepository;
        this.feedbackRepository = feedbackRepository;
        this.publicationRepository = publicationRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public SubmissionReviewDTO getReviewData(Long submissionId, Long attemptId) {
        AssignmentSubmission submission = submissionRepository.findByIdWithDetails(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException("Submission not found with ID: " + submissionId));

        List<AssignmentSubmissionAttempt> attempts = attemptRepository.findBySubmissionIdOrderByAttemptNumberAsc(submissionId);
        if (attempts.isEmpty()) {
            throw new SubmissionValidationException("No attempts found for submission ID: " + submissionId);
        }

        AssignmentSubmissionAttempt selectedAttempt;
        if (attemptId != null) {
            selectedAttempt = attempts.stream()
                    .filter(a -> a.getId().equals(attemptId))
                    .findFirst()
                    .orElse(attempts.get(attempts.size() - 1));
        } else {
            selectedAttempt = attempts.get(attempts.size() - 1);
        }

        boolean isGradePublished = false;
        if (submission.getAssignment() != null && submission.getAssignment().getClassSection() != null) {
            Optional<GradePublication> pub = publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(
                    submission.getAssignment().getClassSection().getId()
            );
            isGradePublished = pub.isPresent() && pub.get().getStatus() == PublicationStatus.PUBLISHED;
        }

        SubmissionDetailsDTO detailsDTO = new SubmissionDetailsDTO(submission, false, isGradePublished);
        SubmissionAttemptDTO selectedDTO = new SubmissionAttemptDTO(selectedAttempt, false);
        List<SubmissionAttemptDTO> allDTOs = attempts.stream()
                .map(a -> new SubmissionAttemptDTO(a, false))
                .toList();

        Long assessmentId = submission.getAssignment() != null && submission.getAssignment().getAssessment() != null
                ? submission.getAssignment().getAssessment().getId()
                : null;
        String assessmentTitle = submission.getAssignment() != null && submission.getAssignment().getAssessment() != null
                ? submission.getAssignment().getAssessment().getTitle()
                : null;

        return new SubmissionReviewDTO(detailsDTO, selectedDTO, allDTOs, assessmentId, assessmentTitle);
    }

    public SubmissionFeedback saveFeedback(Long attemptId, SubmissionFeedbackForm form, Long lecturerId, String lecturerName) {
        return saveFeedback(null, attemptId, form, lecturerId, lecturerName);
    }

    public SubmissionFeedback saveFeedback(Long submissionId, Long attemptId, SubmissionFeedbackForm form,
                                           Long lecturerId, String lecturerName) {
        AssignmentSubmissionAttempt attempt = attemptRepository.findByIdWithDetails(attemptId)
                .orElseThrow(() -> new SubmissionNotFoundException("Attempt not found with ID: " + attemptId));
        if (submissionId != null && !submissionId.equals(attempt.getSubmission().getId())) {
            throw new SubmissionNotFoundException("The selected attempt does not belong to this submission.");
        }

        SubmissionFeedback feedback = new SubmissionFeedback(
                attempt,
                lecturerId,
                lecturerName,
                form.getGeneralFeedback(),
                form.getStrengths(),
                form.getAreasForImprovement(),
                form.getRevisionInstructions(),
                form.getInternalNotes(),
                form.isStudentVisible()
        );

        SubmissionFeedback saved = feedbackRepository.save(feedback);
        attempt.addFeedback(saved);

        // Keep submission-level feedback synchronized for backward compatibility
        AssignmentSubmission submission = attempt.getSubmission();
        if (form.isStudentVisible() && form.getGeneralFeedback() != null && !form.getGeneralFeedback().isBlank()) {
            submission.setFeedback(form.getGeneralFeedback());
            submissionRepository.save(submission);
        }

        notificationService.notifyFeedbackAdded(submission, saved);
        return saved;
    }

    public AssignmentSubmission returnForRevision(Long submissionId, Long attemptId, SubmissionRevisionForm form,
                                                 Long lecturerId, String lecturerName) {
        AssignmentSubmission submission = submissionRepository.findByIdWithDetails(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException("Submission not found with ID: " + submissionId));

        AssignmentSubmissionAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new SubmissionNotFoundException("Attempt not found with ID: " + attemptId));

        LocalDateTime now = LocalDateTime.now();
        attempt.setAttemptStatus(SubmissionAttemptStatus.RETURNED_FOR_REVISION);
        attempt.setUpdatedAt(now);
        attemptRepository.save(attempt);

        submission.setStatus(SubmissionStatus.RETURNED_FOR_REVISION);
        submission.setReturnedAt(now);
        AssignmentSubmission saved = submissionRepository.save(submission);

        // Record revision instructions as feedback
        SubmissionFeedback feedback = new SubmissionFeedback(
                attempt,
                lecturerId,
                lecturerName,
                form.getReason(),
                null,
                null,
                form.getRevisionInstructions(),
                "Returned for revision by " + lecturerName + " at " + now,
                true
        );
        feedbackRepository.save(feedback);

        notificationService.notifyReturnedForRevision(saved, form.getRevisionInstructions());
        return saved;
    }
}

