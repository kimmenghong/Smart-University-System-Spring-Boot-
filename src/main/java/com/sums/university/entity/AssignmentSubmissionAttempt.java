package com.sums.university.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "assignment_submission_attempts",
    indexes = {
        @Index(name = "idx_attempt_submission", columnList = "submission_id"),
        @Index(name = "idx_attempt_status", columnList = "attempt_status")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_submission_attempt_number", columnNames = {"submission_id", "attempt_number"})
    }
)
public class AssignmentSubmissionAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submission_id", nullable = false)
    private AssignmentSubmission submission;

    @Column(name = "attempt_number", nullable = false)
    private Integer attemptNumber;

    @Column(name = "submitted_text", length = org.hibernate.Length.LONG32)
    private String submittedText;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "deadline_snapshot")
    private LocalDateTime deadlineSnapshot;

    @Column(name = "is_late", nullable = false)
    private boolean isLate = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "attempt_status", nullable = false, length = 40)
    private SubmissionAttemptStatus attemptStatus = SubmissionAttemptStatus.SUBMITTED;

    @Column(precision = 6, scale = 2)
    private BigDecimal score;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    @OneToMany(mappedBy = "attempt", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SubmissionAttachment> attachments = new ArrayList<>();

    @OneToMany(mappedBy = "attempt", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SubmissionFeedback> feedbackList = new ArrayList<>();

    public AssignmentSubmissionAttempt() {
        this.createdAt = LocalDateTime.now();
    }

    public AssignmentSubmissionAttempt(AssignmentSubmission submission, Integer attemptNumber,
                                      String submittedText, LocalDateTime submittedAt,
                                      LocalDateTime deadlineSnapshot, boolean isLate,
                                      SubmissionAttemptStatus attemptStatus) {
        this.submission = submission;
        this.attemptNumber = attemptNumber;
        this.submittedText = submittedText;
        this.submittedAt = submittedAt;
        this.deadlineSnapshot = deadlineSnapshot;
        this.isLate = isLate;
        this.attemptStatus = attemptStatus != null ? attemptStatus : SubmissionAttemptStatus.SUBMITTED;
        this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void addAttachment(SubmissionAttachment attachment) {
        attachments.add(attachment);
        attachment.setAttempt(this);
    }

    public void addFeedback(SubmissionFeedback feedback) {
        feedbackList.add(feedback);
        feedback.setAttempt(this);
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AssignmentSubmission getSubmission() {
        return submission;
    }

    public void setSubmission(AssignmentSubmission submission) {
        this.submission = submission;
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

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public List<SubmissionAttachment> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<SubmissionAttachment> attachments) {
        this.attachments = attachments;
    }

    public List<SubmissionFeedback> getFeedbackList() {
        return feedbackList;
    }

    public void setFeedbackList(List<SubmissionFeedback> feedbackList) {
        this.feedbackList = feedbackList;
    }
}

