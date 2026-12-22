package com.sums.university.service;

import com.sums.university.entity.*;
import com.sums.university.repository.AssignmentSubmissionAttemptRepository;
import com.sums.university.repository.SubmissionAttachmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SubmissionAttemptService {

    private final AssignmentSubmissionAttemptRepository attemptRepository;
    private final SubmissionAttachmentRepository attachmentRepository;

    public SubmissionAttemptService(AssignmentSubmissionAttemptRepository attemptRepository,
                                    SubmissionAttachmentRepository attachmentRepository) {
        this.attemptRepository = attemptRepository;
        this.attachmentRepository = attachmentRepository;
    }

    /**
     * Finds or creates a working draft attempt for the given submission.
     */
    public AssignmentSubmissionAttempt getOrCreateDraftAttempt(AssignmentSubmission submission,
                                                               LocalDateTime deadlineSnapshot,
                                                               boolean isLate) {
        Optional<AssignmentSubmissionAttempt> latestOpt =
                attemptRepository.findTopBySubmissionIdOrderByAttemptNumberDesc(submission.getId());

        if (latestOpt.isPresent() && latestOpt.get().getAttemptStatus() == SubmissionAttemptStatus.DRAFT) {
            AssignmentSubmissionAttempt draft = latestOpt.get();
            draft.setDeadlineSnapshot(deadlineSnapshot);
            draft.setLate(isLate);
            draft.setUpdatedAt(LocalDateTime.now());
            return attemptRepository.save(draft);
        }

        int nextAttemptNumber = latestOpt.map(a -> a.getAttemptNumber() + 1).orElse(1);
        AssignmentSubmissionAttempt newDraft = new AssignmentSubmissionAttempt(
                submission,
                nextAttemptNumber,
                "",
                null,
                deadlineSnapshot,
                isLate,
                SubmissionAttemptStatus.DRAFT
        );
        newDraft.setCreatedAt(LocalDateTime.now());
        return attemptRepository.save(newDraft);
    }

    /**
     * Finalizes an attempt from draft to submitted or creates a new submitted attempt.
     */
    public AssignmentSubmissionAttempt finalizeAttempt(AssignmentSubmission submission,
                                                       String text,
                                                       LocalDateTime deadlineSnapshot,
                                                       boolean isLate) {
        Optional<AssignmentSubmissionAttempt> latestOpt =
                attemptRepository.findTopBySubmissionIdOrderByAttemptNumberDesc(submission.getId());

        AssignmentSubmissionAttempt attempt;
        SubmissionAttemptStatus finalStatus = isLate ? SubmissionAttemptStatus.LATE_SUBMITTED : SubmissionAttemptStatus.SUBMITTED;
        LocalDateTime now = LocalDateTime.now();

        if (latestOpt.isPresent() && latestOpt.get().getAttemptStatus() == SubmissionAttemptStatus.DRAFT) {
            attempt = latestOpt.get();
            attempt.setSubmittedText(text);
            attempt.setSubmittedAt(now);
            attempt.setDeadlineSnapshot(deadlineSnapshot);
            attempt.setLate(isLate);
            attempt.setAttemptStatus(finalStatus);
            attempt.setUpdatedAt(now);
        } else {
            int nextAttemptNumber = latestOpt.map(a -> a.getAttemptNumber() + 1).orElse(1);
            attempt = new AssignmentSubmissionAttempt(
                    submission,
                    nextAttemptNumber,
                    text,
                    now,
                    deadlineSnapshot,
                    isLate,
                    finalStatus
            );
        }

        return attemptRepository.save(attempt);
    }

    /**
     * Adds an attachment to an attempt.
     */
    public SubmissionAttachment addAttachmentToAttempt(AssignmentSubmissionAttempt attempt,
                                                      SubmissionFileService.StoredSubmissionFileResult fileResult) {
        SubmissionAttachment attachment = new SubmissionAttachment(
                attempt,
                fileResult.getStorageKey(),
                fileResult.getOriginalFilename(),
                fileResult.getStoredFilename(),
                fileResult.getContentType(),
                fileResult.getFileSizeBytes(),
                fileResult.getChecksumSha256(),
                fileResult.getUploadedBy()
        );
        SubmissionAttachment saved = attachmentRepository.save(attachment);
        attempt.addAttachment(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<AssignmentSubmissionAttempt> getAttemptsBySubmissionId(Long submissionId) {
        return attemptRepository.findBySubmissionIdOrderByAttemptNumberAsc(submissionId);
    }

    @Transactional(readOnly = true)
    public Optional<AssignmentSubmissionAttempt> getAttemptById(Long id) {
        var attempt = attemptRepository.findByIdWithDetails(id);
        // Fetch feedback separately from the attachment collection inside this transaction.
        attempt.ifPresent(value -> org.hibernate.Hibernate.initialize(value.getFeedbackList()));
        return attempt;
    }
}

