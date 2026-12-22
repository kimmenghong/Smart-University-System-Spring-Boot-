package com.sums.university.dto.submissions;

import jakarta.validation.constraints.NotNull;

public class SubmissionFeedbackForm {

    @NotNull(message = "Attempt ID is required")
    private Long attemptId;

    private String generalFeedback;
    private String strengths;
    private String areasForImprovement;
    private String revisionInstructions;
    private String internalNotes;
    private boolean studentVisible = true;

    public SubmissionFeedbackForm() {}

    public SubmissionFeedbackForm(Long attemptId) {
        this.attemptId = attemptId;
    }

    public Long getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(Long attemptId) {
        this.attemptId = attemptId;
    }

    public String getGeneralFeedback() {
        return generalFeedback;
    }

    public void setGeneralFeedback(String generalFeedback) {
        this.generalFeedback = generalFeedback;
    }

    public String getStrengths() {
        return strengths;
    }

    public void setStrengths(String strengths) {
        this.strengths = strengths;
    }

    public String getAreasForImprovement() {
        return areasForImprovement;
    }

    public void setAreasForImprovement(String areasForImprovement) {
        this.areasForImprovement = areasForImprovement;
    }

    public String getRevisionInstructions() {
        return revisionInstructions;
    }

    public void setRevisionInstructions(String revisionInstructions) {
        this.revisionInstructions = revisionInstructions;
    }

    public String getInternalNotes() {
        return internalNotes;
    }

    public void setInternalNotes(String internalNotes) {
        this.internalNotes = internalNotes;
    }

    public boolean isStudentVisible() {
        return studentVisible;
    }

    public void setStudentVisible(boolean studentVisible) {
        this.studentVisible = studentVisible;
    }
}

