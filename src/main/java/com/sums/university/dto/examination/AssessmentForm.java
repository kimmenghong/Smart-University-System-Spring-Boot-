package com.sums.university.dto.examination;

import com.sums.university.entity.Assessment;
import com.sums.university.entity.AssessmentStatus;
import com.sums.university.entity.AssessmentType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AssessmentForm {

    private Long id;

    @NotNull(message = "Class section is required")
    private Long classSectionId;

    private String assessmentCode;

    @NotBlank(message = "Assessment title is required")
    private String title;

    private String description;

    @NotNull(message = "Assessment type is required")
    private AssessmentType type = AssessmentType.QUIZ;

    @NotNull(message = "Maximum score is required")
    @DecimalMin(value = "0.01", message = "Maximum score must be strictly positive")
    private BigDecimal maxScore = new BigDecimal("100.00");

    @NotNull(message = "Weight percentage is required")
    @DecimalMin(value = "0.01", message = "Weight percentage must be strictly positive")
    @DecimalMax(value = "100.00", message = "Weight percentage cannot exceed 100.00%")
    private BigDecimal weightPercentage = new BigDecimal("20.00");

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dueDate;

    private String instructions;

    private boolean published = false;

    private AssessmentStatus status = AssessmentStatus.DRAFT;

    public AssessmentForm() {}

    public AssessmentForm(Assessment assessment) {
        if (assessment != null) {
            this.id = assessment.getId();
            this.classSectionId = assessment.getClassSection() != null ? assessment.getClassSection().getId() : null;
            this.assessmentCode = assessment.getAssessmentCode();
            this.title = assessment.getTitle();
            this.description = assessment.getDescription();
            this.type = assessment.getType();
            this.maxScore = assessment.getMaxScore();
            this.weightPercentage = assessment.getWeightPercentage();
            this.dueDate = assessment.getDueDate();
            this.instructions = assessment.getInstructions();
            this.published = assessment.isPublished();
            this.status = assessment.getStatus();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getClassSectionId() {
        return classSectionId;
    }

    public void setClassSectionId(Long classSectionId) {
        this.classSectionId = classSectionId;
    }

    public String getAssessmentCode() {
        return assessmentCode;
    }

    public void setAssessmentCode(String assessmentCode) {
        this.assessmentCode = assessmentCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description != null ? description : instructions;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public AssessmentType getType() {
        return type;
    }

    public void setType(AssessmentType type) {
        this.type = type;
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

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public String getInstructions() {
        return instructions != null ? instructions : description;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public AssessmentStatus getStatus() {
        return status;
    }

    public void setStatus(AssessmentStatus status) {
        this.status = status;
    }
}

