package com.sums.university.dto.grades;

import java.math.BigDecimal;

public class GradeEntryRowDTO {

    private Long studentId;
    private String studentCode;
    private String studentName;
    private BigDecimal score;
    private BigDecimal maxScore;
    private String feedback;

    public GradeEntryRowDTO() {}

    public GradeEntryRowDTO(Long studentId, String studentCode, String studentName,
                            BigDecimal score, BigDecimal maxScore, String feedback) {
        this.studentId = studentId;
        this.studentCode = studentCode;
        this.studentName = studentName;
        this.score = score;
        this.maxScore = maxScore;
        this.feedback = feedback;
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
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
}
