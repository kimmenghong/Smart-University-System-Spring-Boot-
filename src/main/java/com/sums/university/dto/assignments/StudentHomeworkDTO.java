package com.sums.university.dto.assignments;

import com.sums.university.entity.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class StudentHomeworkDTO {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private Long id;
    private String title;
    private String description;
    private String instructions;
    private AssignmentType assignmentType;
    private SubmissionType submissionType;
    private BigDecimal maxScore;
    private LocalDateTime openingAt;
    private LocalDateTime dueAt;
    private LocalDateTime closingAt;
    private AssignmentDeadlineState deadlineState;
    private Boolean allowLateSubmission;
    private String latePolicyCode;

    // Course & Section info
    private Long classSectionId;
    private String sectionCode;
    private String courseCode;
    private String courseTitle;
    private String lecturerName;

    // Submission info
    private boolean submitted;
    private Long submissionId;
    private LocalDateTime submittedAt;
    private String submissionStatus;
    private BigDecimal grade;
    private String feedback;
    private boolean graded;
    private boolean canSubmit;

    private List<AssignmentAttachmentDTO> attachments = new ArrayList<>();

    public StudentHomeworkDTO() {}

    public StudentHomeworkDTO(Assignment a, AssignmentSubmission sub, AssignmentDeadlineState deadlineState, boolean canSubmit) {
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
            this.deadlineState = deadlineState;
            this.allowLateSubmission = a.getAllowLateSubmission();
            this.latePolicyCode = a.getLatePolicyCode();
            this.canSubmit = canSubmit;

            if (a.getClassSection() != null) {
                ClassSection sec = a.getClassSection();
                this.classSectionId = sec.getId();
                this.sectionCode = sec.getSectionCode();
                if (sec.getCourse() != null) {
                    this.courseCode = sec.getCourse().getCourseCode();
                    this.courseTitle = sec.getCourse().getTitle();
                }
                if (sec.getLecturer() != null) {
                    this.lecturerName = sec.getLecturer().getFullName();
                }
            }

            if (a.getAttachments() != null) {
                for (AssignmentAttachment att : a.getAttachments()) {
                    if ("ACTIVE".equalsIgnoreCase(att.getAttachmentStatus())) {
                        this.attachments.add(new AssignmentAttachmentDTO(att));
                    }
                }
            }
        }

        if (sub != null) {
            this.submitted = true;
            this.submissionId = sub.getId();
            this.submittedAt = sub.getSubmittedAt();
            this.submissionStatus = sub.getStatus() != null ? sub.getStatus().name() : "SUBMITTED";
            this.grade = sub.getGrade();
            this.feedback = sub.getFeedback();
            this.graded = sub.getGrade() != null;
        } else {
            this.submitted = false;
            this.graded = false;
        }
    }

    public String getFormattedDueAt() {
        return dueAt != null ? dueAt.format(FORMATTER) : "N/A";
    }

    public String getFormattedOpeningAt() {
        return openingAt != null ? openingAt.format(FORMATTER) : "Open";
    }

    public String getFormattedSubmittedAt() {
        return submittedAt != null ? submittedAt.format(FORMATTER) : "";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Long getClassSectionId() {
        return classSectionId;
    }

    public void setClassSectionId(Long classSectionId) {
        this.classSectionId = classSectionId;
    }

    public String getSectionCode() {
        return sectionCode;
    }

    public void setSectionCode(String sectionCode) {
        this.sectionCode = sectionCode;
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

    public String getLecturerName() {
        return lecturerName;
    }

    public void setLecturerName(String lecturerName) {
        this.lecturerName = lecturerName;
    }

    public boolean isSubmitted() {
        return submitted;
    }

    public void setSubmitted(boolean submitted) {
        this.submitted = submitted;
    }

    public Long getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public String getSubmissionStatus() {
        return submissionStatus;
    }

    public void setSubmissionStatus(String submissionStatus) {
        this.submissionStatus = submissionStatus;
    }

    public BigDecimal getGrade() {
        return grade;
    }

    public void setGrade(BigDecimal grade) {
        this.grade = grade;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public boolean isGraded() {
        return graded;
    }

    public void setGraded(boolean graded) {
        this.graded = graded;
    }

    public boolean isCanSubmit() {
        return canSubmit;
    }

    public void setCanSubmit(boolean canSubmit) {
        this.canSubmit = canSubmit;
    }

    public List<AssignmentAttachmentDTO> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<AssignmentAttachmentDTO> attachments) {
        this.attachments = attachments;
    }
}

