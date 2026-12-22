package com.sums.university.dto.assignments;

import com.sums.university.entity.AssignmentSubmission;
import com.sums.university.entity.SubmissionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class LecturerSubmissionReviewDTO {

    private Long submissionId;
    private Long studentId;
    private String studentCode;
    private String studentName;
    private String submissionText;
    private boolean hasFile;
    private String originalFileName;
    private Long fileSizeBytes;
    private LocalDateTime submittedAt;
    private SubmissionStatus status;
    private BigDecimal grade;
    private String feedback;
    private String gradedBy;

    public LecturerSubmissionReviewDTO() {}

    public LecturerSubmissionReviewDTO(AssignmentSubmission sub) {
        this.submissionId = sub.getId();
        if (sub.getStudent() != null) {
            this.studentId = sub.getStudent().getId();
            this.studentCode = sub.getStudent().getStudentCode();
            this.studentName = sub.getStudent().getFullName();
        }
        this.submissionText = sub.getSubmissionText();
        this.hasFile = sub.getFilePath() != null && !sub.getFilePath().isBlank();
        this.originalFileName = sub.getOriginalFileName();
        this.fileSizeBytes = sub.getFileSizeBytes();
        this.submittedAt = sub.getSubmittedAt();
        this.status = sub.getStatus();
        this.grade = sub.getGrade();
        this.feedback = sub.getFeedback();
        this.gradedBy = sub.getGradedBy();
    }

    public Long getSubmissionId() {
        return submissionId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getSubmissionText() {
        return submissionText;
    }

    public boolean isHasFile() {
        return hasFile;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public Long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public SubmissionStatus getStatus() {
        return status;
    }

    public BigDecimal getGrade() {
        return grade;
    }

    public String getFeedback() {
        return feedback;
    }

    public String getGradedBy() {
        return gradedBy;
    }
}
