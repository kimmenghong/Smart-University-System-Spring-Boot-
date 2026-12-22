package com.sums.university.dto.submissions;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class SubmissionGradeForm {

    @NotNull(message = "Submission ID is required")
    private Long submissionId;

    private Long attemptId;

    @NotNull(message = "Grade score is required")
    @DecimalMin(value = "0.0", message = "Score cannot be negative")
    private BigDecimal score;

    private String generalFeedback;

    private boolean syncWithAssessment = true;

    public SubmissionGradeForm() {}

    public SubmissionGradeForm(Long submissionId, Long attemptId) {
        this.submissionId = submissionId;
        this.attemptId = attemptId;
    }

    public Long getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }

    public Long getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(Long attemptId) {
        this.attemptId = attemptId;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public String getGeneralFeedback() {
        return generalFeedback;
    }

    public void setGeneralFeedback(String generalFeedback) {
        this.generalFeedback = generalFeedback;
    }

    public boolean isSyncWithAssessment() {
        return syncWithAssessment;
    }

    public void setSyncWithAssessment(boolean syncWithAssessment) {
        this.syncWithAssessment = syncWithAssessment;
    }
}

