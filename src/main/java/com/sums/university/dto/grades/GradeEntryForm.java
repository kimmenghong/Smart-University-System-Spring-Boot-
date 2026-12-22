package com.sums.university.dto.grades;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class GradeEntryForm {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    private String studentCode;
    private String studentName;

    @DecimalMin(value = "0.00", message = "Score cannot be negative")
    @DecimalMax(value = "1000.00", message = "Score exceeds reasonable limits")
    private BigDecimal score;

    @Size(max = 1000, message = "Feedback cannot exceed 1000 characters")
    private String feedback;

    private String gradingStatus = "GRADED";

    public GradeEntryForm() {}

    public GradeEntryForm(Long studentId, BigDecimal score, String feedback) {
        this.studentId = studentId;
        this.score = score;
        this.feedback = feedback;
        this.gradingStatus = (score != null) ? "GRADED" : "NOT_GRADED";
    }

    public GradeEntryForm(Long studentId, String studentCode, String studentName, BigDecimal score, String feedback) {
        this.studentId = studentId;
        this.studentCode = studentCode;
        this.studentName = studentName;
        this.score = score;
        this.feedback = feedback;
        this.gradingStatus = (score != null) ? "GRADED" : "NOT_GRADED";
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

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
        if (score != null) {
            this.gradingStatus = "GRADED";
        }
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public String getGradingStatus() {
        return gradingStatus;
    }

    public void setGradingStatus(String gradingStatus) {
        this.gradingStatus = gradingStatus;
    }
}
