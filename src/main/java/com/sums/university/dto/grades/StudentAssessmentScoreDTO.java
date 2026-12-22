package com.sums.university.dto.grades;

import com.sums.university.entity.AssessmentType;

import java.math.BigDecimal;

public class StudentAssessmentScoreDTO {

    private Long assessmentId;
    private String title;
    private AssessmentType type;
    private BigDecimal maxScore;
    private BigDecimal weightPercentage;
    private BigDecimal obtainedScore;
    private BigDecimal percentage;
    private BigDecimal contribution;
    private String feedback;
    private String gradingStatus;
    private boolean published;

    public StudentAssessmentScoreDTO() {}

    public StudentAssessmentScoreDTO(Long assessmentId, String title, AssessmentType type,
                                     BigDecimal maxScore, BigDecimal weightPercentage,
                                     BigDecimal obtainedScore, BigDecimal percentage,
                                     String feedback, boolean published) {
        this.assessmentId = assessmentId;
        this.title = title;
        this.type = type;
        this.maxScore = maxScore;
        this.weightPercentage = weightPercentage;
        this.obtainedScore = obtainedScore;
        this.percentage = percentage;
        this.feedback = feedback;
        this.published = published;
    }

    public StudentAssessmentScoreDTO(Long assessmentId, String title, AssessmentType type,
                                     BigDecimal maxScore, BigDecimal weightPercentage,
                                     BigDecimal obtainedScore, BigDecimal percentage,
                                     BigDecimal contribution, String feedback,
                                     String gradingStatus, boolean published) {
        this.assessmentId = assessmentId;
        this.title = title;
        this.type = type;
        this.maxScore = maxScore;
        this.weightPercentage = weightPercentage;
        this.obtainedScore = obtainedScore;
        this.percentage = percentage;
        this.contribution = contribution;
        this.feedback = feedback;
        this.gradingStatus = gradingStatus;
        this.published = published;
    }

    public Long getAssessmentId() {
        return assessmentId;
    }

    public String getTitle() {
        return title;
    }

    public AssessmentType getType() {
        return type;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public BigDecimal getWeightPercentage() {
        return weightPercentage;
    }

    public BigDecimal getObtainedScore() {
        return obtainedScore;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public String getFeedback() {
        return feedback;
    }

    public BigDecimal getContribution() {
        return contribution;
    }

    public void setContribution(BigDecimal contribution) {
        this.contribution = contribution;
    }

    public String getGradingStatus() {
        return gradingStatus;
    }

    public void setGradingStatus(String gradingStatus) {
        this.gradingStatus = gradingStatus;
    }

    public boolean isPublished() {
        return published;
    }
}
