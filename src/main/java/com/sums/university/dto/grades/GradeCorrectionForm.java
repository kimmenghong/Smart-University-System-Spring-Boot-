package com.sums.university.dto.grades;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class GradeCorrectionForm {

    private Long assessmentScoreId;

    @NotNull(message = "Assessment ID is required")
    private Long assessmentId;

    @NotNull(message = "Student ID is required")
    private Long studentId;

    private String studentCode;
    private String studentName;
    private String assessmentTitle;
    private BigDecimal currentScore;

    @NotNull(message = "New score is required")
    @DecimalMin(value = "0.00", message = "New score cannot be negative")
    private BigDecimal newScore;

    @NotBlank(message = "Correction reason is mandatory for grade audit compliance")
    @Size(min = 5, max = 500, message = "Correction reason must be between 5 and 500 characters")
    private String reason;

    private String feedback;

    public GradeCorrectionForm() {}

    public Long getAssessmentScoreId() {
        return assessmentScoreId;
    }

    public void setAssessmentScoreId(Long assessmentScoreId) {
        this.assessmentScoreId = assessmentScoreId;
    }

    public Long getAssessmentId() {
        return assessmentId;
    }

    public void setAssessmentId(Long assessmentId) {
        this.assessmentId = assessmentId;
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

    public String getAssessmentTitle() {
        return assessmentTitle;
    }

    public void setAssessmentTitle(String assessmentTitle) {
        this.assessmentTitle = assessmentTitle;
    }

    public BigDecimal getCurrentScore() {
        return currentScore;
    }

    public void setCurrentScore(BigDecimal currentScore) {
        this.currentScore = currentScore;
    }

    public BigDecimal getNewScore() {
        return newScore;
    }

    public void setNewScore(BigDecimal newScore) {
        this.newScore = newScore;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
}
