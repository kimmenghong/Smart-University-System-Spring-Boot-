package com.sums.university.dto.submissions;

import com.sums.university.entity.SubmissionFeedback;
import java.time.LocalDateTime;

public class SubmissionFeedbackDTO {

    private Long id;
    private Long attemptId;
    private Long lecturerId;
    private String lecturerName;
    private String generalFeedback;
    private String strengths;
    private String areasForImprovement;
    private String revisionInstructions;
    private String internalNotes;
    private boolean isStudentVisible;
    private LocalDateTime createdAt;

    public SubmissionFeedbackDTO() {}

    public SubmissionFeedbackDTO(SubmissionFeedback feedback) {
        if (feedback != null) {
            this.id = feedback.getId();
            this.attemptId = feedback.getAttempt() != null ? feedback.getAttempt().getId() : null;
            this.lecturerId = feedback.getLecturerId();
            this.lecturerName = feedback.getLecturerName();
            this.generalFeedback = feedback.getGeneralFeedback();
            this.strengths = feedback.getStrengths();
            this.areasForImprovement = feedback.getAreasForImprovement();
            this.revisionInstructions = feedback.getRevisionInstructions();
            this.internalNotes = feedback.getInternalNotes();
            this.isStudentVisible = feedback.isStudentVisible();
            this.createdAt = feedback.getCreatedAt();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(Long attemptId) {
        this.attemptId = attemptId;
    }

    public Long getLecturerId() {
        return lecturerId;
    }

    public void setLecturerId(Long lecturerId) {
        this.lecturerId = lecturerId;
    }

    public String getLecturerName() {
        return lecturerName;
    }

    public void setLecturerName(String lecturerName) {
        this.lecturerName = lecturerName;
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
        return isStudentVisible;
    }

    public void setStudentVisible(boolean studentVisible) {
        isStudentVisible = studentVisible;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

