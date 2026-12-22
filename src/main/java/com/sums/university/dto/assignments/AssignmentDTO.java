package com.sums.university.dto.assignments;

import com.sums.university.entity.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AssignmentDTO {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private Long id;
    private Long classSectionId;
    private String sectionCode;
    private String sectionName;
    private Long courseId;
    private String courseCode;
    private String courseTitle;
    private String departmentName;
    private String lecturerName;
    private String title;
    private String description;
    private String instructions;
    private AssignmentType assignmentType;
    private SubmissionType submissionType;
    private BigDecimal maxScore;
    private LocalDateTime openingAt;
    private LocalDateTime dueAt;
    private LocalDateTime closingAt;
    private AssignmentStatus status;
    private AssignmentDeadlineState deadlineState;
    private Boolean allowLateSubmission;
    private String latePolicyCode;
    private Long assessmentId;
    private String assessmentTitle;
    private Long createdByUserId;
    private String createdByName;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private int attachmentCount;
    private List<AssignmentAttachmentDTO> attachments = new ArrayList<>();

    public AssignmentDTO() {}

    public AssignmentDTO(Assignment a, AssignmentDeadlineState deadlineState) {
        if (a != null) {
            this.id = a.getId();
            this.title = a.getTitle();
            this.description = a.getDescription();
            this.instructions = a.getInstructions() != null ? a.getInstructions() : a.getDescription();
            this.assignmentType = a.getAssignmentType() != null ? a.getAssignmentType() : AssignmentType.HOMEWORK;
            this.submissionType = a.getSubmissionType();
            this.maxScore = a.getMaxScore();
            this.openingAt = a.getOpeningAt();
            this.dueAt = a.getDueAt();
            this.closingAt = a.getClosingAt();
            this.status = a.getStatus();
            this.deadlineState = deadlineState;
            this.allowLateSubmission = a.getAllowLateSubmission();
            this.latePolicyCode = a.getLatePolicyCode();
            this.publishedAt = a.getPublishedAt();
            this.createdAt = a.getCreatedAt();
            this.updatedAt = a.getUpdatedAt();

            if (a.getClassSection() != null) {
                ClassSection sec = a.getClassSection();
                this.classSectionId = sec.getId();
                this.sectionCode = sec.getSectionCode();
                this.sectionName = sec.getDisplayName();
                if (sec.getCourse() != null) {
                    this.courseId = sec.getCourse().getId();
                    this.courseCode = sec.getCourse().getCourseCode();
                    this.courseTitle = sec.getCourse().getTitle();
                    this.departmentName = sec.getCourse().getDepartment();
                }
                if (sec.getLecturer() != null) {
                    this.lecturerName = sec.getLecturer().getFullName();
                }
            }

            if (a.getAssessment() != null) {
                this.assessmentId = a.getAssessment().getId();
                this.assessmentTitle = a.getAssessment().getTitle();
            }

            if (a.getCreatedBy() != null) {
                this.createdByUserId = a.getCreatedBy().getId();
                this.createdByName = a.getCreatedBy().getFullName();
            }

            if (a.getAttachments() != null) {
                this.attachmentCount = a.getAttachments().size();
                for (AssignmentAttachment att : a.getAttachments()) {
                    this.attachments.add(new AssignmentAttachmentDTO(att));
                }
            }
        }
    }

    public String getFormattedDueAt() {
        return dueAt != null ? dueAt.format(FORMATTER) : "N/A";
    }

    public String getFormattedOpeningAt() {
        return openingAt != null ? openingAt.format(FORMATTER) : "Immediately";
    }

    public String getFormattedClosingAt() {
        return closingAt != null ? closingAt.format(FORMATTER) : "Strict at Due Date";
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

    public String getSectionCode() {
        return sectionCode;
    }

    public String getClassSectionCode() {
        return sectionCode;
    }

    public void setSectionCode(String sectionCode) {
        this.sectionCode = sectionCode;
    }

    public String getSectionName() {
        return sectionName;
    }

    public void setSectionName(String sectionName) {
        this.sectionName = sectionName;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getLecturerName() {
        return lecturerName;
    }

    public void setLecturerName(String lecturerName) {
        this.lecturerName = lecturerName;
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

    public SubmissionType getSubmissionType() {
        return submissionType;
    }

    public void setSubmissionType(SubmissionType submissionType) {
        this.submissionType = submissionType;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(BigDecimal maxScore) {
        this.maxScore = maxScore;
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

    public AssignmentStatus getStatus() {
        return status;
    }

    public void setStatus(AssignmentStatus status) {
        this.status = status;
    }

    public AssignmentDeadlineState getDeadlineState() {
        return deadlineState;
    }

    public void setDeadlineState(AssignmentDeadlineState deadlineState) {
        this.deadlineState = deadlineState;
    }

    public Boolean getAllowLateSubmission() {
        return allowLateSubmission;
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

    public String getAssessmentTitle() {
        return assessmentTitle;
    }

    public void setAssessmentTitle(String assessmentTitle) {
        this.assessmentTitle = assessmentTitle;
    }

    public Long getCreatedByUserId() {
        return createdByUserId;
    }

    public void setCreatedByUserId(Long createdByUserId) {
        this.createdByUserId = createdByUserId;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public int getAttachmentCount() {
        return attachmentCount;
    }

    public void setAttachmentCount(int attachmentCount) {
        this.attachmentCount = attachmentCount;
    }

    public List<AssignmentAttachmentDTO> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<AssignmentAttachmentDTO> attachments) {
        this.attachments = attachments;
    }
}

