package com.sums.university.dto.submissions;

import com.sums.university.entity.AssignmentSubmission;
import com.sums.university.entity.SubmissionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class LecturerSubmissionDTO {

    private Long submissionId;
    private Long assignmentId;
    private Long studentId;
    private String studentCode;
    private String studentName;
    private LocalDateTime submittedAt;
    private Integer currentAttemptNumber;
    private SubmissionStatus status;
    private boolean isLate;
    private BigDecimal grade;
    private BigDecimal maxScore;
    private boolean hasAttachment;
    private int attachmentCount;

    public LecturerSubmissionDTO() {}

    public LecturerSubmissionDTO(AssignmentSubmission sub) {
        if (sub != null) {
            this.submissionId = sub.getId();
            this.studentId = sub.getStudent() != null ? sub.getStudent().getId() : null;
            this.studentCode = sub.getStudent() != null ? sub.getStudent().getStudentCode() : "";
            this.studentName = sub.getStudent() != null ? sub.getStudent().getDisplayName() : "";
            this.submittedAt = sub.getLastSubmittedAt() != null ? sub.getLastSubmittedAt() : sub.getSubmittedAt();
            this.currentAttemptNumber = sub.getCurrentAttemptNumber();
            this.status = sub.getStatus();
            this.isLate = sub.isLate();
            this.grade = sub.getGrade();

            if (sub.getAssignment() != null) {
                this.assignmentId = sub.getAssignment().getId();
                this.maxScore = sub.getAssignment().getMaxScore();
            }

            if (sub.getLatestAttempt() != null && sub.getLatestAttempt().getAttachments() != null) {
                this.attachmentCount = sub.getLatestAttempt().getAttachments().size();
                this.hasAttachment = this.attachmentCount > 0;
            } else if (sub.getFilePath() != null && !sub.getFilePath().isBlank()) {
                this.hasAttachment = true;
                this.attachmentCount = 1;
            }
        }
    }

    // Getters and Setters

    public Long getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }

    public Long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public Integer getCurrentAttemptNumber() {
        return currentAttemptNumber;
    }

    public void setCurrentAttemptNumber(Integer currentAttemptNumber) {
        this.currentAttemptNumber = currentAttemptNumber;
    }

    public SubmissionStatus getStatus() {
        return status;
    }

    public void setStatus(SubmissionStatus status) {
        this.status = status;
    }

    public boolean isLate() {
        return isLate;
    }

    public void setLate(boolean late) {
        isLate = late;
    }

    public BigDecimal getGrade() {
        return grade;
    }

    public void setGrade(BigDecimal grade) {
        this.grade = grade;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public boolean isHasAttachment() {
        return hasAttachment;
    }

    public void setHasAttachment(boolean hasAttachment) {
        this.hasAttachment = hasAttachment;
    }

    public int getAttachmentCount() {
        return attachmentCount;
    }

    public void setAttachmentCount(int attachmentCount) {
        this.attachmentCount = attachmentCount;
    }
}

