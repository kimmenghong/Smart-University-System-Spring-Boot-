package com.sums.university.dto.submissions;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SubmissionRevisionForm {

    @NotNull(message = "Submission ID is required")
    private Long submissionId;

    private Long attemptId;

    @NotBlank(message = "Reason for revision is required")
    private String reason;

    private String revisionInstructions;

    public SubmissionRevisionForm() {}

    public SubmissionRevisionForm(Long submissionId, Long attemptId) {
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

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getRevisionInstructions() {
        return revisionInstructions;
    }

    public void setRevisionInstructions(String revisionInstructions) {
        this.revisionInstructions = revisionInstructions;
    }
}

