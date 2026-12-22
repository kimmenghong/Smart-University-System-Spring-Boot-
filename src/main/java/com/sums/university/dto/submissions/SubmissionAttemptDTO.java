package com.sums.university.dto.submissions;

import com.sums.university.entity.AssignmentSubmissionAttempt;
import com.sums.university.entity.SubmissionAttemptStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SubmissionAttemptDTO {

    private Long id;
    private Long submissionId;
    private Integer attemptNumber;
    private String submittedText;
    private LocalDateTime submittedAt;
    private LocalDateTime deadlineSnapshot;
    private boolean isLate;
    private SubmissionAttemptStatus attemptStatus;
    private BigDecimal score;
    private LocalDateTime createdAt;
    private List<SubmissionAttachmentDTO> attachments = new ArrayList<>();
    private List<SubmissionFeedbackDTO> feedbackList = new ArrayList<>();

    public SubmissionAttemptDTO() {}

    public SubmissionAttemptDTO(AssignmentSubmissionAttempt attempt, boolean studentView) {
        if (attempt != null) {
            this.id = attempt.getId();
            this.submissionId = attempt.getSubmission() != null ? attempt.getSubmission().getId() : null;
            this.attemptNumber = attempt.getAttemptNumber();
            this.submittedText = attempt.getSubmittedText();
            this.submittedAt = attempt.getSubmittedAt();
            this.deadlineSnapshot = attempt.getDeadlineSnapshot();
            this.isLate = attempt.isLate();
            this.attemptStatus = attempt.getAttemptStatus();
            this.score = attempt.getScore();
            this.createdAt = attempt.getCreatedAt();

            if (attempt.getAttachments() != null) {
                this.attachments = attempt.getAttachments().stream()
                        .map(SubmissionAttachmentDTO::new)
                        .toList();
            }

            if (attempt.getFeedbackList() != null) {
                this.feedbackList = attempt.getFeedbackList().stream()
                        .filter(f -> !studentView || f.isStudentVisible())
                        .map(SubmissionFeedbackDTO::new)
                        .toList();
            }
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }

    public Integer getAttemptNumber() {
        return attemptNumber;
    }

    public void setAttemptNumber(Integer attemptNumber) {
        this.attemptNumber = attemptNumber;
    }

    public String getSubmittedText() {
        return submittedText;
    }

    public void setSubmittedText(String submittedText) {
        this.submittedText = submittedText;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public LocalDateTime getDeadlineSnapshot() {
        return deadlineSnapshot;
    }

    public void setDeadlineSnapshot(LocalDateTime deadlineSnapshot) {
        this.deadlineSnapshot = deadlineSnapshot;
    }

    public boolean isLate() {
        return isLate;
    }

    public void setLate(boolean late) {
        isLate = late;
    }

    public SubmissionAttemptStatus getAttemptStatus() {
        return attemptStatus;
    }

    public void setAttemptStatus(SubmissionAttemptStatus attemptStatus) {
        this.attemptStatus = attemptStatus;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<SubmissionAttachmentDTO> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<SubmissionAttachmentDTO> attachments) {
        this.attachments = attachments;
    }

    public List<SubmissionFeedbackDTO> getFeedbackList() {
        return feedbackList;
    }

    public void setFeedbackList(List<SubmissionFeedbackDTO> feedbackList) {
        this.feedbackList = feedbackList;
    }
}

