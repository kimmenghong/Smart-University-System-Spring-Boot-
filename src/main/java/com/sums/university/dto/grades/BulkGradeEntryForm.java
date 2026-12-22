package com.sums.university.dto.grades;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class BulkGradeEntryForm {

    @NotNull(message = "Assessment ID is required")
    private Long assessmentId;

    private String assessmentTitle;
    private BigDecimal maxScore;
    private BigDecimal weightPercentage;
    private Long classSectionId;
    private String courseName;
    private String sectionName;

    @Valid
    private List<GradeEntryForm> entries = new ArrayList<>();

    public BulkGradeEntryForm() {}

    public Long getAssessmentId() {
        return assessmentId;
    }

    public void setAssessmentId(Long assessmentId) {
        this.assessmentId = assessmentId;
    }

    public String getAssessmentTitle() {
        return assessmentTitle;
    }

    public void setAssessmentTitle(String assessmentTitle) {
        this.assessmentTitle = assessmentTitle;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public BigDecimal getWeightPercentage() {
        return weightPercentage;
    }

    public void setWeightPercentage(BigDecimal weightPercentage) {
        this.weightPercentage = weightPercentage;
    }

    public Long getClassSectionId() {
        return classSectionId;
    }

    public void setClassSectionId(Long classSectionId) {
        this.classSectionId = classSectionId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getSectionName() {
        return sectionName;
    }

    public void setSectionName(String sectionName) {
        this.sectionName = sectionName;
    }

    public List<GradeEntryForm> getEntries() {
        return entries;
    }

    public void setEntries(List<GradeEntryForm> entries) {
        this.entries = entries;
    }
}

