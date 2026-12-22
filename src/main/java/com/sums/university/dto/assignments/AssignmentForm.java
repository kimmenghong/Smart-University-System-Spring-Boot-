package com.sums.university.dto.assignments;

import com.sums.university.entity.Assignment;
import com.sums.university.entity.AssignmentStatus;
import com.sums.university.entity.AssignmentType;
import com.sums.university.entity.SubmissionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AssignmentForm {

    private Long id;

    @NotNull(message = "Class section is required")
    private Long classSectionId;

    @NotBlank(message = "Assignment title is required")
    @Size(max = 200, message = "Assignment title must not exceed 200 characters")
    private String title;

    private String description;

    private String instructions;

    @NotNull(message = "Assignment type is required")
    private AssignmentType assignmentType = AssignmentType.HOMEWORK;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime openingAt;

    @NotNull(message = "Due date and time is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dueAt;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime closingAt;

    @NotNull(message = "Maximum score is required")
    @DecimalMin(value = "1.00", message = "Maximum score must be at least 1.00")
    private BigDecimal maxScore = new BigDecimal("100.00");

    @NotNull(message = "Submission type is required")
    private SubmissionType submissionType = SubmissionType.BOTH;

    private AssignmentStatus status = AssignmentStatus.DRAFT;

    private Boolean allowLateSubmission = false;

    private String latePolicyCode;

    private Long assessmentId;

    private List<MultipartFile> resourceFiles = new ArrayList<>();

    public AssignmentForm() {}

    public AssignmentForm(Assignment a) {
        if (a != null) {
            this.id = a.getId();
            this.classSectionId = a.getClassSection() != null ? a.getClassSection().getId() : null;
            this.title = a.getTitle();
            this.description = a.getDescription();
            this.instructions = a.getInstructions() != null ? a.getInstructions() : a.getDescription();
            this.assignmentType = a.getAssignmentType() != null ? a.getAssignmentType() : AssignmentType.HOMEWORK;
            this.openingAt = a.getOpeningAt();
            this.dueAt = a.getDueAt();
            this.closingAt = a.getClosingAt();
            this.maxScore = a.getMaxScore();
            this.submissionType = a.getSubmissionType();
            this.status = a.getStatus();
            this.allowLateSubmission = a.getAllowLateSubmission();
            this.latePolicyCode = a.getLatePolicyCode();
            this.assessmentId = a.getAssessment() != null ? a.getAssessment().getId() : null;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public AssignmentType getAssignmentType() {
        return assignmentType;
    }

    public void setAssignmentType(AssignmentType assignmentType) {
        this.assignmentType = assignmentType;
    }

    public LocalDateTime getOpeningAt() {
        return openingAt;
    }

    public void setOpeningAt(LocalDateTime openingAt) {
        this.openingAt = openingAt;
    }

    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public void setDueAt(LocalDateTime dueAt) {
        this.dueAt = dueAt;
    }

    public LocalDateTime getClosingAt() {
        return closingAt;
    }

    public void setClosingAt(LocalDateTime closingAt) {
        this.closingAt = closingAt;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    public SubmissionType getSubmissionType() {
        return submissionType;
    }

    public void setSubmissionType(SubmissionType submissionType) {
        this.submissionType = submissionType;
    }

    public AssignmentStatus getStatus() {
        return status;
    }

    public void setStatus(AssignmentStatus status) {
        this.status = status;
    }

    public Boolean getAllowLateSubmission() {
        return allowLateSubmission != null && allowLateSubmission;
    }

    public void setAllowLateSubmission(Boolean allowLateSubmission) {
        this.allowLateSubmission = allowLateSubmission;
    }

    public String getLatePolicyCode() {
        return latePolicyCode;
    }

    public void setLatePolicyCode(String latePolicyCode) {
        this.latePolicyCode = latePolicyCode;
    }

    public Long getAssessmentId() {
        return assessmentId;
    }

    public void setAssessmentId(Long assessmentId) {
        this.assessmentId = assessmentId;
    }

    public List<MultipartFile> getResourceFiles() {
        return resourceFiles;
    }

    public void setResourceFiles(List<MultipartFile> resourceFiles) {
        this.resourceFiles = resourceFiles;
    }
}
